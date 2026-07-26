package com.habiba.salonos.sync.status

import android.content.Context
import androidx.room.withTransaction
import com.habiba.salonos.catalog.data.local.dao.CatalogDao
import com.habiba.salonos.catalog.sync.CatalogSyncPayloads
import com.habiba.salonos.customers.data.local.CustomerDao
import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.conflict.ConflictResolution
import com.habiba.salonos.sync.conflict.SyncConflict
import com.habiba.salonos.sync.conflict.SyncConflictStatus
import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.tenant.CloudTenantContextStore
import com.habiba.salonos.sync.worker.SalonSyncWorker
import com.habiba.salonos.sync.repository.SyncRepository
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload.longValue
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload.stringValue
import com.habiba.salonos.sync.serializer.SyncPayloadSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonObject
import java.time.LocalDateTime
import java.util.UUID

class SyncStatusRepository(
    private val appContext: Context,
    private val database: SalonDatabase,
    private val syncDao: SyncDao,
    private val tenantContextStore: CloudTenantContextStore,
    private val syncRepository: SyncRepository,
    private val customerDao: CustomerDao,
    private val catalogDao: CatalogDao,
    private val payloadSerializer: SyncPayloadSerializer = SyncPayloadSerializer()
) {
    suspend fun snapshot(): SyncStatusSnapshot {
        val pending = syncDao.activeMutationCount()
        val pendingAppointments = syncDao.activeMutationCountByType(SyncEntityType.APPOINTMENT)
        val pendingInvoices = syncDao.activeMutationCountByType(SyncEntityType.INVOICE)
        val pendingPayments = syncDao.activeMutationCountByType(SyncEntityType.PAYMENT)
        val financialManualReview = syncDao.financialManualReviewCount()
        val conflicts = syncDao.unresolvedConflictCount()
        val lastSuccess = syncDao.lastSuccessfulSyncAt()
        val hasTenant = tenantContextStore.currentSelection() != null
        return SyncStatusSnapshot(
            pendingCount = pending,
            conflictCount = conflicts,
            lastSuccessfulSync = lastSuccess,
            state = when {
                !hasTenant -> "TENANT_SELECTION_REQUIRED"
                financialManualReview > 0 -> "FINANCIAL_MANUAL_REVIEW"
                conflicts > 0 -> "Conflict"
                pending > 0 -> "Pending"
                lastSuccess == null -> "Needs cloud login"
                else -> "Up to date"
            },
            safeMessage = when {
                !hasTenant -> "Cloud sync needs exactly one active organization and branch."
                financialManualReview > 0 -> "Financial sync requires manual review."
                pendingPayments > 0 -> "Payments awaiting sync remain recorded on this device. Do not enter the same payment again on another device."
                lastSuccess == null -> "Cloud sync is waiting for a test owner login."
                else -> null
            },
            pendingAppointments = pendingAppointments,
            pendingInvoices = pendingInvoices,
            pendingPayments = pendingPayments,
            financialManualReviewCount = financialManualReview
        )
    }

    fun observeConflicts(): Flow<List<SyncConflict>> {
        return syncDao.observeUnresolvedConflicts().map { rows -> rows.map { it.toDomain() } }
    }

    fun syncNow() {
        SalonSyncWorker.enqueueSyncNow(appContext)
    }

    suspend fun resolveKeepLocal(conflictId: UUID) {
        database.withTransaction {
            val conflict = requireNotNull(syncDao.getConflict(conflictId)) {
                "Cannot resolve missing sync conflict"
            }.toDomain()
            val now = LocalDateTime.now()
            val context = replacementContext(conflict)
            val operation = SyncOperation.UPDATE
            val replacementVersion = (conflict.remoteVersion ?: conflict.localVersion ?: 1L) + 1L
            val snapshotPayload = conflict.localSnapshot ?: syncDao.latestLocalMutationForEntity(conflict.entityType, conflict.entityId)?.payloadJson
            val payload = when (conflict.entityType) {
                SyncEntityType.CUSTOMER -> {
                    val customer = customerFromLocalPayload(
                        payloadJson = requireNotNull(snapshotPayload) { "Cannot keep local customer because the local snapshot is missing" },
                        context = context,
                        updatedAt = now
                    )
                    customerDao.upsertFromRemote(customer)
                    rewritePayloadVersion(requireNotNull(snapshotPayload), replacementVersion, now, context)
                }
                SyncEntityType.CATALOG_ITEM -> {
                    val item = catalogDao.getItemById(UUID.fromString(conflict.entityId)) ?: requireNotNull(catalogDao.getItemById(UUID.fromString(conflict.entityId))) {
                        "Cannot keep local catalog item because the local row is missing"
                    }
                    CatalogSyncPayloads.item(
                        item = item.copy(updatedAt = now, version = replacementVersion),
                        operation = operation
                    )
                }
                SyncEntityType.CATALOG_CATEGORY -> {
                    val category = requireNotNull(catalogDao.getCategoryById(UUID.fromString(conflict.entityId))) {
                        "Cannot keep local catalog category because the local row is missing"
                    }
                    CatalogSyncPayloads.category(
                        category = category.copy(updatedAt = now, version = replacementVersion),
                        operation = operation
                    )
                }
                else -> error("Keep Local replacement is not supported for ${conflict.entityType}")
            }

            syncDao.cancelActiveMutationsForEntity(
                entityType = conflict.entityType,
                entityId = conflict.entityId,
                now = now,
                reason = "Superseded by Keep Local conflict resolution"
            )
            syncRepository.enqueueMutation(
                entityType = conflict.entityType,
                entityId = conflict.entityId,
                operation = operation,
                priority = SyncPriority.HIGH,
                payloadJson = payload,
                context = context,
                entityVersion = replacementVersion,
                now = now
            )
            syncDao.resolveConflict(conflictId, SyncConflictStatus.KEEP_LOCAL, ConflictResolution.KEEP_LOCAL, now)
        }
    }

    suspend fun resolveKeepRemote(conflictId: UUID) {
        syncDao.resolveConflict(conflictId, SyncConflictStatus.KEEP_REMOTE, ConflictResolution.KEEP_REMOTE, LocalDateTime.now())
    }

    private fun replacementContext(conflict: SyncConflict): SyncContext {
        val selection = tenantContextStore.currentSelection()
            ?: error("TENANT_SELECTION_REQUIRED")
        check(selection.organizationId == conflict.organizationId) {
            "Cannot resolve conflict for a different organization"
        }
        conflict.branchId?.let { branchId ->
            check(selection.branchId == branchId) {
                "Cannot resolve conflict for a different branch"
            }
        }
        return SyncContext(
            organizationId = conflict.organizationId,
            branchId = conflict.branchId ?: selection.branchId,
            deviceId = selection.deviceId
        )
    }

    private fun rewritePayloadVersion(payloadJson: String, entityVersion: Long, updatedAt: LocalDateTime, context: SyncContext): String {
        val payload = CanonicalSyncPayload.requireValidPayload(payloadJson)
        val data = payload["data"] as? JsonObject
        return CanonicalSyncPayload.encode(
            entityType = SyncEntityType.valueOf(requireNotNull(payload.stringValue("entityType"))),
            entityId = requireNotNull(payload.stringValue("entityId")),
            operation = SyncOperation.UPDATE,
            entityVersion = entityVersion,
            organizationId = context.organizationId,
            branchId = context.branchId,
            updatedAt = updatedAt.toString(),
            deletedAt = payload.stringValue("deletedAt"),
            data = data
        )
    }

    private fun customerFromLocalPayload(payloadJson: String, context: SyncContext, updatedAt: LocalDateTime): CustomerEntity {
        val payload = CanonicalSyncPayload.requireValidPayload(payloadJson)
        val data = requireNotNull(payload["data"] as? JsonObject) { "Customer local snapshot missing data" }
        return CustomerEntity(
            id = UUID.fromString(requireNotNull(payload.stringValue("entityId"))),
            branchId = UUID.fromString(context.branchId),
            firstName = data.stringValue("firstName").orEmpty(),
            lastName = data.stringValue("lastName").orEmpty(),
            phone = data.stringValue("phone"),
            alternatePhone = data.stringValue("alternatePhone"),
            email = data.stringValue("email"),
            gender = data.stringValue("gender"),
            birthday = data.stringValue("birthday")?.let(LocalDateTime::parse),
            anniversary = data.stringValue("anniversary")?.let(LocalDateTime::parse),
            address = data.stringValue("address"),
            city = data.stringValue("city"),
            notes = data.stringValue("notes"),
            referralSource = data.stringValue("referralSource"),
            preferredStaffId = data.stringValue("preferredStaffId")?.let(UUID::fromString),
            preferredLanguage = data.stringValue("preferredLanguage"),
            loyaltyPoints = data.longValue("loyaltyPoints")?.toInt() ?: 0,
            totalVisits = data.longValue("totalVisits")?.toInt() ?: 0,
            totalSpentMinor = data.longValue("totalSpentMinor") ?: 0L,
            totalSpentCurrency = data.stringValue("totalSpentCurrency") ?: "PKR",
            lastVisit = data.stringValue("lastVisit")?.let(LocalDateTime::parse),
            status = runCatching { CustomerStatus.valueOf(data.stringValue("status") ?: CustomerStatus.Active.name) }.getOrDefault(CustomerStatus.Active),
            syncState = SyncStatus.PENDING,
            createdAt = data.stringValue("createdAt")?.let(LocalDateTime::parse) ?: updatedAt,
            updatedAt = updatedAt,
            deletedAt = payload.stringValue("deletedAt")?.let(LocalDateTime::parse)
        )
    }
}

data class SyncStatusSnapshot(
    val state: String,
    val pendingCount: Int,
    val conflictCount: Int,
    val lastSuccessfulSync: LocalDateTime?,
    val safeMessage: String?,
    val pendingAppointments: Int = 0,
    val pendingInvoices: Int = 0,
    val pendingPayments: Int = 0,
    val financialManualReviewCount: Int = 0
)
