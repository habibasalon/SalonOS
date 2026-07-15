package com.habiba.salonos.payments.domain.posting

import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.payments.domain.model.CustomerBalanceLedger
import com.habiba.salonos.payments.domain.model.Payment
import com.habiba.salonos.payments.domain.model.PaymentHistory
import com.habiba.salonos.payments.domain.model.PaymentMethod
import com.habiba.salonos.payments.domain.model.PaymentSplit
import com.habiba.salonos.payments.domain.model.Refund
import com.habiba.salonos.payments.domain.model.RefundItem
import com.habiba.salonos.payments.domain.model.TransactionLedger
import com.habiba.salonos.shared.domain.money.Money

data class PaymentPostingRequest(
    val invoiceId: String,
    val invoiceStatus: InvoiceStatus,
    val invoiceBalance: Money,
    val requestedTotal: Money,
    val splits: List<PaymentSplit>,
    val idempotencyKey: String?,
    val existingIdempotencyKeys: Set<String> = emptySet()
)

data class RefundPostingRequest(
    val originalPayment: Payment,
    val refundableAmount: Money,
    val requestedRefund: Money,
    val cumulativeRefunded: Money,
    val items: List<RefundItem>,
    val idempotencyKey: String?,
    val existingIdempotencyKeys: Set<String> = emptySet()
)

data class AdvancePostingRequest(
    val customerId: String,
    val amount: Money,
    val idempotencyKey: String?,
    val existingIdempotencyKeys: Set<String> = emptySet()
)

data class InvoiceFinancialState(
    val invoiceId: String,
    val paidAmount: Money,
    val remainingAmount: Money,
    val status: InvoiceStatus
)

data class PaymentPostingBundle(
    val payment: Payment?,
    val splits: List<PaymentSplit>,
    val history: List<PaymentHistory>,
    val transactionLedger: List<TransactionLedger>,
    val customerCreditMovements: List<CustomerBalanceLedger>,
    val updatedInvoiceState: InvoiceFinancialState?,
    val syncMutationKey: String?
)

sealed class PaymentPostingResult {
    data class Accepted(val bundle: PaymentPostingBundle) : PaymentPostingResult()
    data class Rejected(val reason: String) : PaymentPostingResult()
}

data class PaymentMethodFields(
    val method: PaymentMethod,
    val referenceNumber: String?,
    val gatewayTransactionId: String?
)
