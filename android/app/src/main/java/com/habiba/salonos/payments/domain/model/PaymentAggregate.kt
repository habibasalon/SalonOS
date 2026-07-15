package com.habiba.salonos.payments.domain.model

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money

data class PaymentAggregate(
    val payment: Payment,
    val splits: List<PaymentSplit>,
    val history: List<PaymentHistory>,
    val transactionLedger: List<TransactionLedger> = emptyList(),
    val refunds: List<RefundAggregate> = emptyList()
)

data class Payment(
    val id: String,
    val paymentNumber: String,
    val invoiceId: String?,
    val customerId: String?,
    val branchId: String,
    val totalAmount: Money,
    val currency: CurrencyCode,
    val exchangeRateBasisPoints: Int,
    val receivedAt: Long,
    val notes: String?,
    val status: PaymentStatus,
    val receiptId: String?,
    
    // Future-proof nullable fields
    val tipAmount: Money? = null,
    val serviceCharge: Money? = null,
    val cashback: Money? = null,
    val exchangeFee: Money? = null,
    val promotionId: String? = null,
    val couponId: String? = null,
    val membershipId: String? = null,
    val loyaltyTransactionId: String? = null,
    val offlineTransactionId: String? = null,
    val reconciliationBatchId: String? = null,
    val bankSettlementDate: Long? = null,

    // Audit fields
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val syncState: SyncStatus,
    val version: Int,
    val createdBy: String,
    val updatedBy: String,
    val approvedBy: String? = null,
    val deviceId: String
)

data class PaymentSplit(
    val id: String,
    val paymentId: String,
    val method: PaymentMethod,
    val amount: Money,
    val referenceNumber: String?,
    val approvalCode: String?,
    val gatewayResponse: String?,
    val terminalId: String?,
    val paymentGateway: String?,
    val gatewayTransactionId: String?
)

data class PaymentHistory(
    val id: String,
    val paymentId: String,
    val fieldName: String,
    val oldValue: String?,
    val newValue: String?,
    val timestamp: Long,
    val changedBy: String,
    val deviceId: String,
    val branchId: String,
    val syncState: SyncStatus,
    val version: Int
)
