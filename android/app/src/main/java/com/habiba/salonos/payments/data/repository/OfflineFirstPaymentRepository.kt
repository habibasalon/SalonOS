package com.habiba.salonos.payments.data.repository

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.payments.data.local.dao.PaymentDao
import com.habiba.salonos.invoices.data.local.dao.InvoiceDao
import com.habiba.salonos.shared.database.SalonDatabase
import androidx.room.withTransaction
import com.habiba.salonos.payments.data.local.entity.PaymentEntity
import com.habiba.salonos.payments.data.local.entity.PaymentHistoryEntity
import com.habiba.salonos.payments.data.local.entity.PaymentSplitEntity
import com.habiba.salonos.payments.data.local.entity.TransactionLedgerEntity
import com.habiba.salonos.payments.domain.model.*
import com.habiba.salonos.payments.domain.repository.PaymentRepository
import com.habiba.salonos.payments.domain.repository.InvoicePaymentUpdate
import com.habiba.salonos.payments.sync.PaymentSyncPayloads
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import com.habiba.salonos.sync.domain.SyncPriority
import com.habiba.salonos.sync.repository.SyncContextProvider
import com.habiba.salonos.sync.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class OfflineFirstPaymentRepository(
    private val database: SalonDatabase,
    private val paymentDao: PaymentDao,
    private val invoiceDao: InvoiceDao,
    private val syncRepository: SyncRepository,
    private val syncContextProvider: SyncContextProvider,
) : PaymentRepository {

    override suspend fun savePayment(aggregate: PaymentAggregate) {
        val paymentEntity = aggregate.payment.toEntity()
        val splitEntities = aggregate.splits.map { it.toEntity() }
        val historyToSave = aggregate.history.firstOrNull()?.toEntity()
            ?: error("Validated payment aggregate must include a payment history event")
        val ledgerEntry = aggregate.transactionLedger.firstOrNull()?.toEntity()
            ?: error("Validated payment aggregate must include a transaction ledger entry")

        withContext(Dispatchers.IO) {
            database.withTransaction {
                paymentDao.processPaymentWithSplitsAndHistory(
                    payment = paymentEntity,
                    splits = splitEntities,
                    history = historyToSave,
                    transactionLedger = ledgerEntry
                )
                enqueuePayment(aggregate)
            }
        }
    }

    override suspend fun postPayment(aggregate: PaymentAggregate, invoiceUpdate: InvoicePaymentUpdate) {
        val paymentEntity = aggregate.payment.toEntity()
        val splitEntities = aggregate.splits.map { it.toEntity() }
        val history = aggregate.history.firstOrNull()?.toEntity()
            ?: error("Validated payment aggregate must include a payment history event")
        val ledger = aggregate.transactionLedger.firstOrNull()?.toEntity()
            ?: error("Validated payment aggregate must include a transaction ledger entry")
        withContext(Dispatchers.IO) {
            database.withTransaction {
                paymentDao.postPayment(paymentEntity, splitEntities, history, ledger)
                check(invoiceDao.updateFinancialState(
                    invoiceUpdate.invoiceId,
                    invoiceUpdate.paidAmount.amount.toPlainString(),
                    invoiceUpdate.remainingAmount.amount.toPlainString(),
                    invoiceUpdate.status,
                    java.time.LocalDateTime.now(),
                ) == 1) { "Invoice ${invoiceUpdate.invoiceId} no longer exists" }
                enqueuePayment(aggregate)
            }
        }
    }

    override fun observePayment(paymentId: String): Flow<PaymentAggregate?> {
        return combine(
            paymentDao.observePayment(paymentId),
            paymentDao.observePaymentSplits(paymentId),
            paymentDao.observePaymentHistory(paymentId)
        ) { payment, splits, history ->
            if (payment == null) return@combine null

            PaymentAggregate(
                payment = payment.toDomain(),
                splits = splits.map { it.toDomain() },
                history = history.map { it.toDomain() },
                refunds = emptyList() // To be implemented with refund observing
            )
        }
    }

    // --- Mappers ---

    private fun Payment.toEntity() = PaymentEntity(
        id = id,
        paymentNumber = paymentNumber,
        invoiceId = invoiceId,
        customerId = customerId,
        branchId = branchId,
        totalAmountMinor = totalAmount.amountMinor,
        currency = currency.name,
        exchangeRateBasisPoints = exchangeRateBasisPoints,
        receivedAt = receivedAt,
        notes = notes,
        status = status.name,
        receiptId = receiptId,
        tipAmountMinor = tipAmount?.amountMinor,
        serviceChargeMinor = serviceCharge?.amountMinor,
        cashbackMinor = cashback?.amountMinor,
        exchangeFeeMinor = exchangeFee?.amountMinor,
        promotionId = promotionId,
        couponId = couponId,
        membershipId = membershipId,
        loyaltyTransactionId = loyaltyTransactionId,
        offlineTransactionId = offlineTransactionId,
        reconciliationBatchId = reconciliationBatchId,
        bankSettlementDate = bankSettlementDate,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        syncState = syncState.name,
        version = version,
        createdBy = createdBy,
        updatedBy = updatedBy,
        approvedBy = approvedBy,
        deviceId = deviceId
    )

    private fun PaymentEntity.toDomain() = Payment(
        id = id,
        paymentNumber = paymentNumber,
        invoiceId = invoiceId,
        customerId = customerId,
        branchId = branchId,
        totalAmount = Money.fromMinor(totalAmountMinor, CurrencyCode.valueOf(currency)),
        currency = CurrencyCode.valueOf(currency),
        exchangeRateBasisPoints = exchangeRateBasisPoints,
        receivedAt = receivedAt,
        notes = notes,
        status = PaymentStatus.valueOf(status),
        receiptId = receiptId,
        tipAmount = tipAmountMinor?.let { Money.fromMinor(it, CurrencyCode.valueOf(currency)) },
        serviceCharge = serviceChargeMinor?.let { Money.fromMinor(it, CurrencyCode.valueOf(currency)) },
        cashback = cashbackMinor?.let { Money.fromMinor(it, CurrencyCode.valueOf(currency)) },
        exchangeFee = exchangeFeeMinor?.let { Money.fromMinor(it, CurrencyCode.valueOf(currency)) },
        promotionId = promotionId,
        couponId = couponId,
        membershipId = membershipId,
        loyaltyTransactionId = loyaltyTransactionId,
        offlineTransactionId = offlineTransactionId,
        reconciliationBatchId = reconciliationBatchId,
        bankSettlementDate = bankSettlementDate,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        syncState = SyncStatus.valueOf(syncState),
        version = version,
        createdBy = createdBy,
        updatedBy = updatedBy,
        approvedBy = approvedBy,
        deviceId = deviceId
    )

    private fun PaymentSplit.toEntity() = PaymentSplitEntity(
        id = id,
        paymentId = paymentId,
        method = method.name,
        amountMinor = amount.amountMinor,
        currency = amount.currency.name,
        referenceNumber = referenceNumber,
        approvalCode = approvalCode,
        gatewayResponse = gatewayResponse,
        terminalId = terminalId,
        paymentGateway = paymentGateway,
        gatewayTransactionId = gatewayTransactionId
    )

    private fun PaymentSplitEntity.toDomain() = PaymentSplit(
        id = id,
        paymentId = paymentId,
        method = PaymentMethod.valueOf(method),
        amount = Money.fromMinor(amountMinor, CurrencyCode.valueOf(currency)),
        referenceNumber = referenceNumber,
        approvalCode = approvalCode,
        gatewayResponse = gatewayResponse,
        terminalId = terminalId,
        paymentGateway = paymentGateway,
        gatewayTransactionId = gatewayTransactionId
    )

    private fun PaymentHistory.toEntity() = PaymentHistoryEntity(
        id = id,
        paymentId = paymentId,
        fieldName = fieldName,
        oldValue = oldValue,
        newValue = newValue,
        timestamp = timestamp,
        changedBy = changedBy,
        deviceId = deviceId,
        branchId = branchId,
        syncState = syncState.name,
        version = version
    )

    private fun PaymentHistoryEntity.toDomain() = PaymentHistory(
        id = id,
        paymentId = paymentId,
        fieldName = fieldName,
        oldValue = oldValue,
        newValue = newValue,
        timestamp = timestamp,
        changedBy = changedBy,
        deviceId = deviceId,
        branchId = branchId,
        syncState = SyncStatus.valueOf(syncState),
        version = version
    )

    private fun TransactionLedger.toEntity() = TransactionLedgerEntity(
        id = id,
        branchId = branchId,
        entityType = entityType.name,
        entityId = entityId,
        type = type.name,
        amountMinor = amount.amountMinor,
        currency = amount.currency.name,
        createdAt = createdAt,
        createdBy = createdBy,
        deviceId = deviceId,
        syncState = syncState.name,
        version = version
    )

    private suspend fun enqueuePayment(aggregate: PaymentAggregate) {
        val payment = aggregate.payment
        val context = syncContextProvider.selectedContextOrNull(payment.branchId) ?: return
        val entityVersion = payment.version.toLong().coerceAtLeast(1L)
        syncRepository.enqueueMutation(
            entityType = SyncEntityType.PAYMENT,
            entityId = payment.id,
            operation = SyncOperation.CREATE,
            priority = SyncPriority.CRITICAL,
            payloadJson = PaymentSyncPayloads.aggregatePayload(
                aggregate = aggregate,
                operation = SyncOperation.CREATE,
                organizationId = context.organizationId,
                entityVersion = entityVersion
            ),
            context = context,
            dependencyKey = payment.invoiceId?.let { "invoice:$it" },
            entityVersion = entityVersion
        )
    }
}
