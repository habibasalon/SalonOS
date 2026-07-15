package com.habiba.salonos.sync.remote

import androidx.room.withTransaction
import com.habiba.salonos.catalog.data.local.dao.CatalogDao
import com.habiba.salonos.catalog.data.local.entity.CatalogCategoryEntity
import com.habiba.salonos.catalog.data.local.entity.CatalogItemEntity
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.customers.data.local.CustomerDao
import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.shared.database.SalonDatabase
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.conflict.SyncConflict
import com.habiba.salonos.sync.conflict.SyncConflictStatus
import com.habiba.salonos.sync.data.SyncCursorEntity
import com.habiba.salonos.sync.data.SyncDao
import com.habiba.salonos.sync.data.toEntity
import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncMutationStatus
import com.habiba.salonos.sync.worker.RemoteChangeRequest
import com.habiba.salonos.sync.worker.RemoteChangeResult
import com.habiba.salonos.sync.worker.SyncRemoteGateway
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.LocalDateTime
import java.util.UUID

class RemoteToLocalSyncRepository(
    private val database: SalonDatabase,
    private val customerDao: CustomerDao,
    private val catalogDao: CatalogDao,
    private val syncDao: SyncDao,
    private val remoteGateway: SyncRemoteGateway
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun pullFirstWave(context: SyncContext, entityTypes: List<SyncEntityType> = firstWavePullTypes): PullSyncSummary {
        var applied = 0
        var conflicts = 0
        var rejected = 0
        for (entityType in entityTypes) {
            val cursor = syncDao.getCursor(entityType, context.branchId, context.organizationId)
            val result = remoteGateway.fetchRemoteChanges(
                RemoteChangeRequest(
                    organizationId = context.organizationId,
                    branchId = context.branchId,
                    entityType = entityType.name,
                    lastPulledAt = cursor?.lastPulledAt?.toString(),
                    lastRemoteVersion = cursor?.remoteCursor?.toLongOrNull(),
                    cursorToken = cursor?.remoteCursor
                )
            )
            when (result) {
                is RemoteChangeResult.Page -> {
                    for (row in result.rows) {
                        when (applyRemoteRow(context, entityType, row)) {
                            ApplyRemoteRowResult.Applied -> applied += 1
                            ApplyRemoteRowResult.Conflict -> conflicts += 1
                            ApplyRemoteRowResult.Rejected -> rejected += 1
                        }
                    }
                    database.withTransaction {
                        syncDao.upsertCursor(
                            SyncCursorEntity(
                                id = "${entityType}:${context.branchId}:${context.organizationId}",
                                entityType = entityType,
                                branchId = context.branchId,
                                organizationId = context.organizationId,
                                lastPulledAt = LocalDateTime.now(),
                                remoteCursor = result.lastRemoteVersion?.toString(),
                                updatedAt = LocalDateTime.now()
                            )
                        )
                    }
                }
                RemoteChangeResult.NotImplemented,
                is RemoteChangeResult.AuthenticationRequired,
                is RemoteChangeResult.PermanentError,
                is RemoteChangeResult.RetryableError -> Unit
            }
        }
        return PullSyncSummary(applied, conflicts, rejected)
    }

    private suspend fun applyRemoteRow(context: SyncContext, entityType: SyncEntityType, rowJson: String): ApplyRemoteRowResult {
        val row = runCatching { json.parseToJsonElement(rowJson) as? JsonObject }.getOrNull() ?: return ApplyRemoteRowResult.Rejected
        val organizationId = row.stringValue("organization_id") ?: return ApplyRemoteRowResult.Rejected
        val branchId = row.stringValue("branch_id") ?: return ApplyRemoteRowResult.Rejected
        val entityId = row.stringValue("id") ?: return ApplyRemoteRowResult.Rejected
        if (organizationId != context.organizationId || branchId != context.branchId) return ApplyRemoteRowResult.Rejected

        val pending = syncDao.pendingMutationsByEntity(entityType, entityId).any {
            it.status in setOf(SyncMutationStatus.PENDING, SyncMutationStatus.PROCESSING, SyncMutationStatus.FAILED_RETRYABLE, SyncMutationStatus.IN_PROGRESS)
        }
        if (pending) {
            syncDao.upsertConflict(
                SyncConflict(
                    id = UUID.randomUUID(),
                    organizationId = organizationId,
                    branchId = branchId,
                    entityType = entityType,
                    entityId = entityId,
                    localVersion = null,
                    remoteVersion = row.longValue("version"),
                    localSnapshot = null,
                    remoteSnapshot = rowJson,
                    reason = "Pending local edit exists for this ${entityType.name.lowercase()}",
                    status = SyncConflictStatus.UNRESOLVED,
                    createdAt = LocalDateTime.now(),
                    resolvedAt = null,
                    resolution = null
                ).toEntity()
            )
            return ApplyRemoteRowResult.Conflict
        }

        return database.withTransaction {
            when (entityType) {
                SyncEntityType.CUSTOMER -> customerDao.upsertFromRemote(row.toCustomerEntity())
                SyncEntityType.CATALOG_CATEGORY -> catalogDao.upsertCategoryFromRemote(row.toCatalogCategoryEntity())
                SyncEntityType.CATALOG_ITEM -> catalogDao.upsertItemFromRemote(row.toCatalogItemEntity())
                else -> return@withTransaction ApplyRemoteRowResult.Rejected
            }
            ApplyRemoteRowResult.Applied
        }
    }

    private fun JsonObject.toCustomerEntity(): CustomerEntity = CustomerEntity(
        id = UUID.fromString(requireNotNull(stringValue("id"))),
        branchId = UUID.fromString(requireNotNull(stringValue("branch_id"))),
        firstName = stringValue("first_name").orEmpty(),
        lastName = stringValue("last_name").orEmpty(),
        phone = stringValue("phone"),
        alternatePhone = null,
        email = stringValue("email"),
        gender = null,
        birthday = null,
        anniversary = null,
        address = null,
        city = null,
        notes = stringValue("notes"),
        referralSource = null,
        preferredStaffId = null,
        preferredLanguage = null,
        loyaltyPoints = longValue("loyalty_points")?.toInt() ?: 0,
        totalVisits = longValue("total_visits")?.toInt() ?: 0,
        totalSpentMinor = longValue("total_spent_minor") ?: 0L,
        totalSpentCurrency = stringValue("total_spent_currency") ?: "PKR",
        lastVisit = null,
        status = if (stringValue("deleted_at") == null) CustomerStatus.Active else CustomerStatus.Deleted,
        syncState = SyncStatus.SUCCESS,
        createdAt = timeValue("created_at") ?: LocalDateTime.now(),
        updatedAt = timeValue("updated_at") ?: LocalDateTime.now(),
        deletedAt = timeValue("deleted_at")
    )

    private fun JsonObject.toCatalogCategoryEntity(): CatalogCategoryEntity = CatalogCategoryEntity(
        id = UUID.fromString(requireNotNull(stringValue("id"))),
        organizationId = requireNotNull(stringValue("organization_id")),
        branchId = UUID.fromString(requireNotNull(stringValue("branch_id"))),
        name = stringValue("name").orEmpty(),
        description = stringValue("description"),
        type = stringValue("type")?.toCatalogTypeOrNull(),
        sortOrder = longValue("sort_order")?.toInt() ?: 0,
        status = stringValue("status").toCatalogStatus(),
        createdAt = timeValue("created_at") ?: LocalDateTime.now(),
        updatedAt = timeValue("updated_at") ?: LocalDateTime.now(),
        deletedAt = timeValue("deleted_at"),
        syncState = SyncStatus.SUCCESS,
        version = longValue("version") ?: 1L
    )

    private fun JsonObject.toCatalogItemEntity(): CatalogItemEntity = CatalogItemEntity(
        id = UUID.fromString(requireNotNull(stringValue("id"))),
        organizationId = requireNotNull(stringValue("organization_id")),
        branchId = UUID.fromString(requireNotNull(stringValue("branch_id"))),
        type = stringValue("item_type")?.toCatalogTypeOrNull() ?: CatalogItemType.SERVICE,
        categoryId = stringValue("category_id")?.let(UUID::fromString),
        sku = stringValue("sku"),
        barcode = stringValue("barcode"),
        name = stringValue("name").orEmpty(),
        description = stringValue("description"),
        status = stringValue("status").toCatalogStatus(),
        basePriceMinor = longValue("base_price_minor") ?: 0L,
        basePriceCurrency = stringValue("base_price_currency") ?: "PKR",
        costPriceMinor = longValue("cost_price_minor"),
        costPriceCurrency = stringValue("cost_price_currency"),
        taxable = true,
        taxRateBasisPoints = longValue("tax_rate_basis_points")?.toInt() ?: 0,
        durationMinutes = null,
        requiresAppointment = typeValueRequiresAppointment(),
        requiresStaff = false,
        trackInventory = booleanValue("track_inventory") ?: false,
        stockQuantity = longValue("stock_quantity")?.toInt() ?: 0,
        lowStockThreshold = longValue("low_stock_threshold")?.toInt(),
        unit = null,
        brand = null,
        supplierName = null,
        commissionEligible = false,
        commissionRateBasisPoints = null,
        createdAt = timeValue("created_at") ?: LocalDateTime.now(),
        updatedAt = timeValue("updated_at") ?: LocalDateTime.now(),
        deletedAt = timeValue("deleted_at"),
        createdBy = null,
        updatedBy = null,
        syncState = SyncStatus.SUCCESS,
        version = longValue("version") ?: 1L
    )

    private fun JsonObject.typeValueRequiresAppointment(): Boolean = stringValue("item_type")?.uppercase() == "SERVICE"

    private fun String?.toCatalogStatus(): CatalogItemStatus = when (this?.uppercase()) {
        "ARCHIVED", "INACTIVE" -> CatalogItemStatus.ARCHIVED
        else -> CatalogItemStatus.ACTIVE
    }

    private fun String.toCatalogTypeOrNull(): CatalogItemType? = when (uppercase()) {
        "SERVICE" -> CatalogItemType.SERVICE
        "PRODUCT" -> CatalogItemType.PRODUCT
        else -> null
    }

    private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.longValue(name: String): Long? = (this[name] as? JsonPrimitive)?.contentOrNull?.toLongOrNull()
    private fun JsonObject.booleanValue(name: String): Boolean? = (this[name] as? JsonPrimitive)?.contentOrNull?.toBooleanStrictOrNull()
    private fun JsonObject.timeValue(name: String): LocalDateTime? = stringValue(name)?.substringBefore("+")?.removeSuffix("Z")?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }

    companion object {
        val firstWavePullTypes = listOf(SyncEntityType.CUSTOMER, SyncEntityType.CATALOG_CATEGORY, SyncEntityType.CATALOG_ITEM)
    }
}

data class PullSyncSummary(val applied: Int, val conflicts: Int, val rejected: Int)

private enum class ApplyRemoteRowResult {
    Applied,
    Conflict,
    Rejected
}
