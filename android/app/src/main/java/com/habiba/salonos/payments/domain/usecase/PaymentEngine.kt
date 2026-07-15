package com.habiba.salonos.payments.domain.usecase

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.payments.domain.model.*
import com.habiba.salonos.shared.domain.money.MoneyMath
import java.util.UUID

class PaymentEngine(
    private val paymentValidator: PaymentValidator,
    private val paymentNumberGenerator: PaymentNumberGenerator
) {

    fun createPaymentAggregate(
        invoiceId: String?,
        customerId: String?,
        branchId: String,
        splits: List<PaymentSplit>,
        notes: String?,
        createdBy: String,
        deviceId: String
    ): Result<PaymentAggregate> {
        val currency = splits.firstOrNull()?.amount?.currency ?: return Result.failure(IllegalArgumentException("Payment must have at least one split"))
        val totalAmount = MoneyMath.sum(splits.map { it.amount }, currency)
        
        val validationResult = paymentValidator.validatePaymentSplits(splits, totalAmount)
        if (validationResult is PaymentValidator.ValidationResult.Error) {
            return Result.failure(IllegalArgumentException(validationResult.message))
        }

        val paymentId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val payment = Payment(
            id = paymentId,
            paymentNumber = paymentNumberGenerator.generatePaymentNumber(branchId),
            invoiceId = invoiceId,
            customerId = customerId,
            branchId = branchId,
            totalAmount = totalAmount,
            currency = currency,
            exchangeRateBasisPoints = 10_000,
            receivedAt = now,
            notes = notes,
            status = PaymentStatus.CAPTURED, // Assuming immediate capture for basic offline flow
            receiptId = null,
            createdAt = now,
            updatedAt = now,
            syncState = SyncStatus.PENDING,
            version = 1,
            createdBy = createdBy,
            updatedBy = createdBy,
            deviceId = deviceId
        )

        val initializedSplits = splits.map { 
            it.copy(
                id = UUID.randomUUID().toString(),
                paymentId = paymentId
            )
        }

        val history = PaymentHistory(
            id = UUID.randomUUID().toString(),
            paymentId = paymentId,
            fieldName = "status",
            oldValue = null,
            newValue = PaymentStatus.CAPTURED.name,
            timestamp = now,
            changedBy = createdBy,
            deviceId = deviceId,
            branchId = branchId,
            syncState = SyncStatus.PENDING,
            version = 1
        )

        val ledger = generateTransactionLedger(payment, TransactionType.CREDIT)

        return Result.success(
            PaymentAggregate(
                payment = payment,
                splits = initializedSplits,
                history = listOf(history),
                transactionLedger = listOf(ledger)
            )
        )
    }

    fun generateTransactionLedger(
        payment: Payment,
        type: TransactionType
    ): TransactionLedger {
        return TransactionLedger(
            id = UUID.randomUUID().toString(),
            branchId = payment.branchId,
            entityType = EntityType.PAYMENT,
            entityId = payment.id,
            type = type,
            amount = payment.totalAmount,
            createdAt = System.currentTimeMillis(),
            createdBy = payment.createdBy,
            deviceId = payment.deviceId,
            syncState = SyncStatus.PENDING,
            version = 1
        )
    }
}
