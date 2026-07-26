package com.habiba.salonos.sync.remote

import androidx.room.withTransaction
import com.habiba.salonos.appointments.data.local.AppointmentDao
import com.habiba.salonos.appointments.data.local.AppointmentEntity
import com.habiba.salonos.appointments.data.local.AppointmentServiceEntity
import com.habiba.salonos.appointments.data.local.AppointmentTimelineEntity
import com.habiba.salonos.appointments.domain.AppointmentColor
import com.habiba.salonos.appointments.domain.AppointmentStatus
import com.habiba.salonos.appointments.domain.BookingSource
import com.habiba.salonos.appointments.domain.SyncPriority as AppointmentSyncPriority
import com.habiba.salonos.catalog.data.local.dao.CatalogDao
import com.habiba.salonos.catalog.data.local.entity.CatalogCategoryEntity
import com.habiba.salonos.catalog.data.local.entity.CatalogItemEntity
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.customers.data.local.CustomerDao
import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.customers.domain.CustomerStatus
import com.habiba.salonos.invoices.data.local.dao.InvoiceDao
import com.habiba.salonos.invoices.data.local.entity.InvoiceDiscountEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceHistoryEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceItemEntity
import com.habiba.salonos.invoices.data.local.entity.InvoiceTaxEntity
import com.habiba.salonos.invoices.domain.model.DiscountTarget
import com.habiba.salonos.invoices.domain.model.InvoiceItemType
import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.invoices.domain.model.TaxTarget
import com.habiba.salonos.payments.data.local.dao.PaymentDao
import com.habiba.salonos.payments.data.local.entity.PaymentEntity
import com.habiba.salonos.payments.data.local.entity.PaymentHistoryEntity
import com.habiba.salonos.payments.data.local.entity.PaymentSplitEntity
import com.habiba.salonos.payments.data.local.entity.TransactionLedgerEntity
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
import com.habiba.salonos.sync.worker.RemoteChildRowsRequest
import com.habiba.salonos.sync.worker.RemoteChangeRequest
import com.habiba.salonos.sync.worker.RemoteChangeResult
import com.habiba.salonos.sync.worker.SyncRemoteGateway
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.Clock
import java.util.UUID

class RemoteToLocalSyncRepository(
    private val database: SalonDatabase,
    private val customerDao: CustomerDao,
    private val catalogDao: CatalogDao,
    private val appointmentDao: AppointmentDao? = null,
    private val invoiceDao: InvoiceDao? = null,
    private val paymentDao: PaymentDao? = null,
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
            val lastPulledAt = cursor?.lastPulledAt?.takeUnless { it.isAfter(LocalDateTime.now(Clock.systemUTC()).plusMinutes(5)) }
            val result = remoteGateway.fetchRemoteChanges(
                RemoteChangeRequest(
                    organizationId = context.organizationId,
                    branchId = context.branchId,
                    entityType = entityType.name,
                    lastPulledAt = lastPulledAt?.toString(),
                    lastRemoteVersion = cursor?.remoteCursor?.toLongOrNull(),
                    cursorToken = cursor?.remoteCursor
                )
            )
            when (result) {
                is RemoteChangeResult.Page -> {
                    var lastHandledRemoteUpdatedAt: LocalDateTime? = null
                    var lastHandledCursorToken: String? = null
                    var pageRejected = false
                    for (row in result.rows) {
                        when (applyRemoteRow(context, entityType, row)) {
                            ApplyRemoteRowResult.Applied -> {
                                applied += 1
                                lastHandledRemoteUpdatedAt = remoteUpdatedAt(row)
                                lastHandledCursorToken = remoteCursorToken(row)
                            }
                            ApplyRemoteRowResult.Conflict -> {
                                conflicts += 1
                                lastHandledRemoteUpdatedAt = remoteUpdatedAt(row)
                                lastHandledCursorToken = remoteCursorToken(row)
                            }
                            ApplyRemoteRowResult.Rejected -> {
                                rejected += 1
                                pageRejected = true
                            }
                        }
                    }
                    if (!pageRejected && result.rows.isNotEmpty() && lastHandledRemoteUpdatedAt != null) {
                        database.withTransaction {
                            syncDao.upsertCursor(
                                SyncCursorEntity(
                                    id = "${entityType}:${context.branchId}:${context.organizationId}",
                                    entityType = entityType,
                                    branchId = context.branchId,
                                    organizationId = context.organizationId,
                                    lastPulledAt = lastHandledRemoteUpdatedAt,
                                    remoteCursor = lastHandledCursorToken ?: result.nextCursorToken ?: result.lastRemoteVersion?.toString(),
                                    updatedAt = LocalDateTime.now()
                                )
                            )
                        }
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
            val remoteVersion = row.longValue("version")
            val latestLocalMutation = syncDao.latestLocalMutationForEntity(entityType, entityId)
            if (shouldSupersedeRemoteWithPendingLocal(latestLocalMutation?.entityVersion, remoteVersion)) {
                return ApplyRemoteRowResult.Applied
            }
            val existing = syncDao.getOldestUnresolvedConflictForEntity(entityType, entityId)
            if (existing == null) {
                syncDao.upsertConflict(
                    SyncConflict(
                        id = UUID.randomUUID(),
                        organizationId = organizationId,
                        branchId = branchId,
                        entityType = entityType,
                        entityId = entityId,
                        localVersion = null,
                        remoteVersion = remoteVersion,
                        localSnapshot = latestLocalMutation?.payloadJson,
                        remoteSnapshot = rowJson,
                        reason = "Pending local edit exists for this ${entityType.name.lowercase()}",
                        status = SyncConflictStatus.UNRESOLVED,
                        createdAt = LocalDateTime.now(),
                        resolvedAt = null,
                        resolution = null
                    ).toEntity()
                )
            } else {
                syncDao.resolveDuplicateUnresolvedConflictsForEntity(entityType, entityId, existing.id, LocalDateTime.now())
            }
            return ApplyRemoteRowResult.Conflict
        }

        val aggregate = when (entityType) {
            SyncEntityType.APPOINTMENT -> fetchAppointmentAggregate(context, entityId) ?: return ApplyRemoteRowResult.Rejected
            SyncEntityType.INVOICE -> fetchInvoiceAggregate(context, entityId) ?: return ApplyRemoteRowResult.Rejected
            SyncEntityType.PAYMENT -> fetchPaymentAggregate(context, entityId) ?: return ApplyRemoteRowResult.Rejected
            else -> null
        }

        return database.withTransaction {
            when (entityType) {
                SyncEntityType.CUSTOMER -> customerDao.upsertFromRemote(row.toCustomerEntity())
                SyncEntityType.CATALOG_CATEGORY -> catalogDao.upsertCategoryFromRemote(row.toCatalogCategoryEntity())
                SyncEntityType.CATALOG_ITEM -> catalogDao.upsertItemFromRemote(row.toCatalogItemEntity())
                SyncEntityType.APPOINTMENT -> {
                    val remote = aggregate as AppointmentRemoteAggregate
                    appointmentDao?.upsertRemoteAggregate(row.toAppointmentEntity(), remote.services, remote.timeline)
                        ?: return@withTransaction ApplyRemoteRowResult.Rejected
                }
                SyncEntityType.INVOICE -> {
                    val remote = aggregate as InvoiceRemoteAggregate
                    invoiceDao?.upsertRemoteAggregate(row.toInvoiceEntity(), remote.items, remote.discounts, remote.taxes, remote.history)
                        ?: return@withTransaction ApplyRemoteRowResult.Rejected
                }
                SyncEntityType.PAYMENT -> {
                    val remote = aggregate as PaymentRemoteAggregate
                    paymentDao?.appendRemoteAggregate(row.toPaymentEntity(), remote.splits, remote.history, remote.ledger)
                        ?: return@withTransaction ApplyRemoteRowResult.Rejected
                }
                SyncEntityType.PAYMENT_SPLIT -> return@withTransaction ApplyRemoteRowResult.Rejected
                else -> return@withTransaction ApplyRemoteRowResult.Rejected
            }
            ApplyRemoteRowResult.Applied
        }
    }

    private suspend fun fetchAppointmentAggregate(context: SyncContext, appointmentId: String): AppointmentRemoteAggregate? {
        val services = fetchChildRows(context, "appointment_services", "appointment_id", appointmentId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toAppointmentServiceEntity()
        } ?: return null
        val timeline = fetchChildRows(context, "appointment_timeline", "appointment_id", appointmentId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toAppointmentTimelineEntity()
        } ?: return null
        return AppointmentRemoteAggregate(services = services, timeline = timeline)
    }

    private suspend fun fetchInvoiceAggregate(context: SyncContext, invoiceId: String): InvoiceRemoteAggregate? {
        val items = fetchChildRows(context, "invoice_items", "invoice_id", invoiceId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toInvoiceItemEntity()
        } ?: return null
        val discounts = fetchChildRows(context, "invoice_discounts", "invoice_id", invoiceId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toInvoiceDiscountEntity()
        } ?: return null
        val taxes = fetchChildRows(context, "invoice_taxes", "invoice_id", invoiceId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toInvoiceTaxEntity()
        } ?: return null
        val history = fetchChildRows(context, "invoice_status_history", "invoice_id", invoiceId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toInvoiceHistoryEntity()
        } ?: return null
        return InvoiceRemoteAggregate(items = items, discounts = discounts, taxes = taxes, history = history)
    }

    private suspend fun fetchPaymentAggregate(context: SyncContext, paymentId: String): PaymentRemoteAggregate? {
        val splits = fetchChildRows(context, "payment_splits", "payment_id", paymentId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toPaymentSplitEntity()
        } ?: return null
        val history = fetchChildRows(context, "payment_history", "payment_id", paymentId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.toPaymentHistoryEntity()
        } ?: return null
        val ledger = fetchChildRows(context, "transaction_ledger", "entity_id", paymentId)?.mapNotNull { row ->
            parseTenantChild(context, row)?.takeIf { it.stringValue("entity_type")?.equals("PAYMENT", ignoreCase = true) == true }?.toTransactionLedgerEntity()
        } ?: return null
        return PaymentRemoteAggregate(splits = splits, history = history, ledger = ledger)
    }

    private suspend fun fetchChildRows(context: SyncContext, table: String, parentColumn: String, parentId: String): List<String>? {
        return when (val result = remoteGateway.fetchRemoteChildRows(
            RemoteChildRowsRequest(
                organizationId = context.organizationId,
                branchId = context.branchId,
                table = table,
                parentColumn = parentColumn,
                parentId = parentId
            )
        )) {
            is RemoteChangeResult.Page -> result.rows
            else -> null
        }
    }

    private fun parseTenantChild(context: SyncContext, rowJson: String): JsonObject? {
        val row = runCatching { json.parseToJsonElement(rowJson) as? JsonObject }.getOrNull() ?: return null
        val organizationId = row.stringValue("organization_id") ?: return null
        val branchId = row.stringValue("branch_id") ?: return null
        return row.takeIf { organizationId == context.organizationId && branchId == context.branchId }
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

    private fun JsonObject.toAppointmentEntity(): AppointmentEntity = AppointmentEntity(
        id = UUID.fromString(requireNotNull(stringValue("id"))),
        appointmentNumber = stringValue("appointment_number").orEmpty(),
        customerId = UUID.fromString(requireNotNull(stringValue("customer_id"))),
        branchId = UUID.fromString(requireNotNull(stringValue("branch_id"))),
        resourceId = stringValue("resource_id")?.let(UUID::fromString),
        employeeId = stringValue("employee_id")?.let(UUID::fromString) ?: UUID(0, 0),
        date = stringValue("appointment_date")?.let(LocalDate::parse) ?: LocalDate.now(),
        startTime = stringValue("start_time")?.substringBefore("+")?.let(LocalTime::parse) ?: LocalTime.MIDNIGHT,
        endTime = stringValue("end_time")?.substringBefore("+")?.let(LocalTime::parse) ?: LocalTime.MIDNIGHT,
        durationMinutes = longValue("duration_minutes")?.toInt() ?: 1,
        status = stringValue("status").toAppointmentStatus(),
        source = stringValue("source").toBookingSource(),
        colorLabel = stringValue("color_label").toAppointmentColor(),
        isWalkIn = booleanValue("is_walk_in") ?: false,
        parentAppointmentId = stringValue("parent_appointment_id")?.let(UUID::fromString),
        recurrenceRule = stringValue("recurrence_rule"),
        checkedInAt = timeValue("checked_in_at"),
        startedAt = timeValue("started_at"),
        completedAt = timeValue("completed_at"),
        customerNotes = stringValue("customer_notes"),
        internalNotes = stringValue("internal_notes"),
        invoiceId = stringValue("invoice_id")?.let(UUID::fromString),
        createdBy = stringValue("created_by")?.let(UUID::fromString),
        updatedBy = stringValue("updated_by")?.let(UUID::fromString),
        createdAt = timeValue("created_at") ?: LocalDateTime.now(),
        updatedAt = timeValue("updated_at") ?: LocalDateTime.now(),
        deletedAt = timeValue("deleted_at"),
        syncState = SyncStatus.SUCCESS,
        syncPriority = AppointmentSyncPriority.NORMAL
    )

    private fun JsonObject.toInvoiceEntity(): InvoiceEntity {
        val currency = stringValue("currency") ?: "PKR"
        return InvoiceEntity(
            id = UUID.fromString(requireNotNull(stringValue("id"))),
            invoiceNumber = stringValue("invoice_number").orEmpty(),
            branchId = UUID.fromString(requireNotNull(stringValue("branch_id"))),
            customerId = stringValue("customer_id")?.let(UUID::fromString),
            appointmentId = stringValue("appointment_id")?.let(UUID::fromString),
            employeeId = stringValue("employee_id")?.let(UUID::fromString) ?: UUID(0, 0),
            status = stringValue("status").toInvoiceStatus(),
            subtotalAmount = minorToLocalAmount(longValue("subtotal_minor") ?: 0L, currency),
            subtotalCurrency = currency,
            discountTotalAmount = minorToLocalAmount(longValue("discount_total_minor") ?: 0L, currency),
            discountTotalCurrency = currency,
            taxTotalAmount = minorToLocalAmount(longValue("tax_total_minor") ?: 0L, currency),
            taxTotalCurrency = currency,
            grandTotalAmount = minorToLocalAmount(longValue("grand_total_minor") ?: 0L, currency),
            grandTotalCurrency = currency,
            paidAmountAmount = minorToLocalAmount(longValue("paid_amount_minor") ?: 0L, currency),
            paidAmountCurrency = currency,
            remainingAmountAmount = minorToLocalAmount(longValue("remaining_amount_minor") ?: 0L, currency),
            remainingAmountCurrency = currency,
            createdAt = timeValue("created_at") ?: LocalDateTime.now(),
            updatedAt = timeValue("updated_at") ?: LocalDateTime.now(),
            deletedAt = timeValue("deleted_at"),
            createdBy = stringValue("created_by")?.let(UUID::fromString) ?: UUID(0, 0),
            updatedBy = stringValue("updated_by")?.let(UUID::fromString) ?: UUID(0, 0),
            syncState = SyncStatus.SUCCESS,
            notes = stringValue("notes"),
            packageId = stringValue("package_id")?.let(UUID::fromString),
            giftCardId = stringValue("gift_card_id")?.let(UUID::fromString),
            couponId = stringValue("coupon_id")?.let(UUID::fromString),
            membershipId = stringValue("membership_id")?.let(UUID::fromString),
            loyaltyPointsUsed = longValue("loyalty_points_used")?.toInt(),
            loyaltyPointsEarned = longValue("loyalty_points_earned")?.toInt(),
            salesChannel = stringValue("sales_channel"),
            deviceId = stringValue("device_id"),
            cashierId = stringValue("cashier_id")?.let(UUID::fromString)
        )
    }

    private fun JsonObject.toPaymentEntity(): PaymentEntity = PaymentEntity(
        id = requireNotNull(stringValue("id")),
        paymentNumber = stringValue("payment_number").orEmpty(),
        invoiceId = stringValue("invoice_id"),
        customerId = stringValue("customer_id"),
        branchId = requireNotNull(stringValue("branch_id")),
        totalAmountMinor = longValue("total_amount_minor") ?: 0L,
        currency = stringValue("currency") ?: "PKR",
        exchangeRateBasisPoints = longValue("exchange_rate_basis_points")?.toInt() ?: 10000,
        receivedAt = epochMillisValue("received_at") ?: 0L,
        notes = stringValue("notes"),
        status = stringValue("status") ?: "CAPTURED",
        receiptId = stringValue("receipt_id"),
        tipAmountMinor = longValue("tip_amount_minor"),
        serviceChargeMinor = longValue("service_charge_minor"),
        cashbackMinor = longValue("cashback_minor"),
        exchangeFeeMinor = longValue("exchange_fee_minor"),
        promotionId = stringValue("promotion_id"),
        couponId = stringValue("coupon_id"),
        membershipId = stringValue("membership_id"),
        loyaltyTransactionId = stringValue("loyalty_transaction_id"),
        offlineTransactionId = stringValue("offline_transaction_id"),
        reconciliationBatchId = stringValue("reconciliation_batch_id"),
        bankSettlementDate = null,
        createdAt = epochMillisValue("created_at") ?: 0L,
        updatedAt = epochMillisValue("updated_at") ?: 0L,
        deletedAt = epochMillisValue("deleted_at"),
        syncState = SyncStatus.SUCCESS.name,
        version = longValue("version")?.toInt() ?: 1,
        createdBy = stringValue("created_by").orEmpty(),
        updatedBy = stringValue("updated_by").orEmpty(),
        approvedBy = stringValue("approved_by"),
        deviceId = stringValue("device_id").orEmpty()
    )

    private fun JsonObject.toAppointmentServiceEntity(): AppointmentServiceEntity = AppointmentServiceEntity(
        appointmentId = UUID.fromString(requireNotNull(stringValue("appointment_id"))),
        serviceId = stringValue("service_id")?.let(UUID::fromString) ?: UUID(0, 0),
        price = minorToLocalAmount(longValue("price_minor") ?: 0L, stringValue("price_currency") ?: "PKR"),
        durationMinutes = longValue("duration_minutes")?.toInt() ?: 1
    )

    private fun JsonObject.toAppointmentTimelineEntity(): AppointmentTimelineEntity = AppointmentTimelineEntity(
        id = UUID.fromString(requireNotNull(stringValue("id"))),
        appointmentId = UUID.fromString(requireNotNull(stringValue("appointment_id"))),
        oldStatus = null,
        newStatus = stringValue("event_type").toAppointmentStatus(),
        changedBy = stringValue("created_by")?.let(UUID::fromString),
        timestamp = timeValue("occurred_at") ?: timeValue("created_at") ?: LocalDateTime.now()
    )

    private fun JsonObject.toInvoiceItemEntity(): InvoiceItemEntity {
        val currency = stringValue("currency") ?: "PKR"
        return InvoiceItemEntity(
            id = UUID.fromString(requireNotNull(stringValue("id"))),
            invoiceId = UUID.fromString(requireNotNull(stringValue("invoice_id"))),
            type = stringValue("item_type").toInvoiceItemType(),
            referenceId = stringValue("reference_id")?.let(UUID::fromString) ?: UUID(0, 0),
            name = stringValue("name").orEmpty(),
            quantity = longValue("quantity")?.toInt() ?: 1,
            unitPriceAmount = minorToLocalAmount(longValue("unit_price_minor") ?: 0L, currency),
            unitPriceCurrency = currency,
            discountAmount = minorToLocalAmount(longValue("discount_minor") ?: 0L, currency),
            discountCurrency = currency,
            taxAmount = minorToLocalAmount(longValue("tax_minor") ?: 0L, currency),
            taxCurrency = currency,
            lineTotalAmount = minorToLocalAmount(longValue("line_total_minor") ?: 0L, currency),
            lineTotalCurrency = currency,
            employeeId = stringValue("employee_id")?.let(UUID::fromString),
            duration = longValue("duration_minutes")?.toInt(),
            notes = stringValue("notes")
        )
    }

    private fun JsonObject.toInvoiceDiscountEntity(): InvoiceDiscountEntity {
        val currency = stringValue("currency") ?: "PKR"
        return InvoiceDiscountEntity(
            id = UUID.fromString(requireNotNull(stringValue("id"))),
            target = DiscountTarget.INVOICE,
            invoiceId = UUID.fromString(requireNotNull(stringValue("invoice_id"))),
            itemId = null,
            type = stringValue("discount_type").orEmpty(),
            valueAmount = minorToLocalAmount(longValue("amount_minor") ?: 0L, currency),
            valueCurrency = currency,
            reason = stringValue("reason"),
            createdBy = UUID(0, 0)
        )
    }

    private fun JsonObject.toInvoiceTaxEntity(): InvoiceTaxEntity {
        val currency = stringValue("currency") ?: "PKR"
        return InvoiceTaxEntity(
            id = UUID.fromString(requireNotNull(stringValue("id"))),
            target = TaxTarget.INVOICE,
            invoiceId = UUID.fromString(requireNotNull(stringValue("invoice_id"))),
            itemId = null,
            name = stringValue("tax_name").orEmpty(),
            rateBasisPoints = longValue("rate_basis_points")?.toInt() ?: 0,
            amountAmount = minorToLocalAmount(longValue("amount_minor") ?: 0L, currency),
            amountCurrency = currency
        )
    }

    private fun JsonObject.toInvoiceHistoryEntity(): InvoiceHistoryEntity = InvoiceHistoryEntity(
        id = UUID.fromString(requireNotNull(stringValue("id"))),
        invoiceId = UUID.fromString(requireNotNull(stringValue("invoice_id"))),
        fieldChanged = "status",
        oldValue = stringValue("old_status"),
        newValue = stringValue("new_status"),
        changedBy = stringValue("changed_by")?.let(UUID::fromString) ?: UUID(0, 0),
        timestamp = timeValue("changed_at") ?: timeValue("created_at") ?: LocalDateTime.now()
    )

    private fun JsonObject.toPaymentSplitEntity(): PaymentSplitEntity = PaymentSplitEntity(
        id = requireNotNull(stringValue("id")),
        paymentId = requireNotNull(stringValue("payment_id")),
        method = stringValue("method").orEmpty(),
        amountMinor = longValue("amount_minor") ?: 0L,
        currency = stringValue("currency") ?: "PKR",
        referenceNumber = stringValue("reference_number"),
        approvalCode = stringValue("approval_code"),
        gatewayResponse = stringValue("gateway_response"),
        terminalId = stringValue("terminal_id"),
        paymentGateway = stringValue("payment_gateway"),
        gatewayTransactionId = stringValue("gateway_transaction_id")
    )

    private fun JsonObject.toPaymentHistoryEntity(): PaymentHistoryEntity = PaymentHistoryEntity(
        id = requireNotNull(stringValue("id")),
        paymentId = requireNotNull(stringValue("payment_id")),
        fieldName = stringValue("field_name").orEmpty(),
        oldValue = stringValue("old_value"),
        newValue = stringValue("new_value"),
        timestamp = epochMillisValue("changed_at") ?: epochMillisValue("created_at") ?: 0L,
        changedBy = stringValue("changed_by").orEmpty(),
        deviceId = stringValue("device_id").orEmpty(),
        branchId = requireNotNull(stringValue("branch_id")),
        syncState = SyncStatus.SUCCESS.name,
        version = longValue("version")?.toInt() ?: 1
    )

    private fun JsonObject.toTransactionLedgerEntity(): TransactionLedgerEntity = TransactionLedgerEntity(
        id = requireNotNull(stringValue("id")),
        branchId = requireNotNull(stringValue("branch_id")),
        entityType = stringValue("entity_type").orEmpty(),
        entityId = stringValue("entity_id").orEmpty(),
        type = stringValue("ledger_type").orEmpty(),
        amountMinor = longValue("amount_minor") ?: 0L,
        currency = stringValue("currency") ?: "PKR",
        createdAt = epochMillisValue("created_at") ?: 0L,
        createdBy = stringValue("created_by").orEmpty(),
        deviceId = stringValue("device_id").orEmpty(),
        syncState = SyncStatus.SUCCESS.name,
        version = longValue("version")?.toInt() ?: 1
    )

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
    private fun JsonObject.epochMillisValue(name: String): Long? = timeValue(name)?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
    private fun remoteUpdatedAt(rowJson: String): LocalDateTime? {
        val row = runCatching { json.parseToJsonElement(rowJson) as? JsonObject }.getOrNull() ?: return null
        return row.timeValue("updated_at")
    }

    private fun remoteCursorToken(rowJson: String): String? {
        val row = runCatching { json.parseToJsonElement(rowJson) as? JsonObject }.getOrNull() ?: return null
        val updatedAt = row.stringValue("updated_at") ?: return null
        val id = row.stringValue("id") ?: return null
        val version = row.stringValue("version").orEmpty()
        return listOf(updatedAt, id, version).joinToString("|")
    }

    private fun maxOfNullable(first: LocalDateTime?, second: LocalDateTime?): LocalDateTime? = when {
        first == null -> second
        second == null -> first
        first.isAfter(second) -> first
        else -> second
    }

    private fun String?.toAppointmentStatus(): AppointmentStatus = runCatching {
        AppointmentStatus.valueOf(this?.uppercase() ?: AppointmentStatus.SCHEDULED.name)
    }.getOrDefault(AppointmentStatus.SCHEDULED)

    private fun String?.toBookingSource(): BookingSource = runCatching {
        BookingSource.entries.first { it.name.equals(this ?: BookingSource.WalkIn.name, ignoreCase = true) }
    }.getOrDefault(BookingSource.WalkIn)

    private fun String?.toAppointmentColor(): AppointmentColor = runCatching {
        AppointmentColor.valueOf(this ?: AppointmentColor.Default.name)
    }.getOrDefault(AppointmentColor.Default)

    private fun String?.toInvoiceStatus(): InvoiceStatus = runCatching {
        InvoiceStatus.valueOf(this?.uppercase() ?: InvoiceStatus.DRAFT.name)
    }.getOrDefault(InvoiceStatus.DRAFT)

    private fun String?.toInvoiceItemType(): InvoiceItemType = runCatching {
        InvoiceItemType.valueOf(this?.uppercase() ?: InvoiceItemType.SERVICE.name)
    }.getOrDefault(InvoiceItemType.SERVICE)

    private fun minorToLocalAmount(minor: Long, currency: String): String {
        val scale = when (currency.uppercase()) {
            "PKR" -> 0
            else -> 2
        }
        return java.math.BigDecimal(minor).movePointLeft(scale).toPlainString()
    }

    companion object {
        val firstWavePullTypes = listOf(SyncEntityType.CUSTOMER, SyncEntityType.CATALOG_CATEGORY, SyncEntityType.CATALOG_ITEM)
        val phase21_2PullTypes = listOf(SyncEntityType.APPOINTMENT, SyncEntityType.INVOICE, SyncEntityType.PAYMENT)

        internal fun shouldSupersedeRemoteWithPendingLocal(localEntityVersion: Long?, remoteEntityVersion: Long?): Boolean {
            return localEntityVersion != null && remoteEntityVersion != null && localEntityVersion > remoteEntityVersion
        }
    }
}

data class PullSyncSummary(val applied: Int, val conflicts: Int, val rejected: Int)

private data class AppointmentRemoteAggregate(
    val services: List<AppointmentServiceEntity>,
    val timeline: List<AppointmentTimelineEntity>
)

private data class InvoiceRemoteAggregate(
    val items: List<InvoiceItemEntity>,
    val discounts: List<InvoiceDiscountEntity>,
    val taxes: List<InvoiceTaxEntity>,
    val history: List<InvoiceHistoryEntity>
)

private data class PaymentRemoteAggregate(
    val splits: List<PaymentSplitEntity>,
    val history: List<PaymentHistoryEntity>,
    val ledger: List<TransactionLedgerEntity>
)

private enum class ApplyRemoteRowResult {
    Applied,
    Conflict,
    Rejected
}
