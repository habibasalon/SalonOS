package com.habiba.salonos.payments.domain.posting

import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.payments.domain.model.PaymentStatus
import com.habiba.salonos.shared.domain.money.MoneyMath

class PaymentPostingEngine {
    fun validatePayment(request: PaymentPostingRequest): PaymentPostingResult {
        if (!request.requestedTotal.isPositive()) return reject("Payment amount must be greater than zero")
        if (request.splits.isEmpty()) return reject("Payment must include at least one split")
        if (request.idempotencyKey != null && request.idempotencyKey in request.existingIdempotencyKeys) {
            return reject("Duplicate idempotency key")
        }
        if (request.invoiceStatus !in setOf(InvoiceStatus.PENDING_PAYMENT, InvoiceStatus.PARTIALLY_PAID)) {
            return reject("Invoice status does not accept payments")
        }
        val splitTotal = try {
            MoneyMath.sum(request.splits.map { it.amount }, request.requestedTotal.currency)
        } catch (e: IllegalArgumentException) {
            return reject("Currency mismatch")
        }
        if (request.splits.any { !it.amount.isPositive() }) return reject("Every split amount must be greater than zero")
        if (splitTotal != request.requestedTotal) return reject("Split total does not match requested payment total")
        if (request.requestedTotal.currency != request.invoiceBalance.currency) return reject("Currency mismatch")
        if (request.requestedTotal > request.invoiceBalance) return reject("Payment exceeds remaining invoice balance")

        val remaining = request.invoiceBalance - request.requestedTotal
        val status = if (remaining.isZero()) InvoiceStatus.PAID else InvoiceStatus.PARTIALLY_PAID
        return PaymentPostingResult.Accepted(
            PaymentPostingBundle(
                payment = null,
                splits = request.splits,
                history = emptyList(),
                transactionLedger = emptyList(),
                customerCreditMovements = emptyList(),
                updatedInvoiceState = InvoiceFinancialState(
                    invoiceId = request.invoiceId,
                    paidAmount = request.requestedTotal,
                    remainingAmount = remaining,
                    status = status
                ),
                syncMutationKey = request.idempotencyKey
            )
        )
    }

    fun validateRefund(request: RefundPostingRequest): PaymentPostingResult {
        if (request.originalPayment.status != PaymentStatus.CAPTURED) return reject("Original payment is not captured")
        if (!request.requestedRefund.isPositive()) return reject("Refund amount must be greater than zero")
        if (request.requestedRefund.currency != request.refundableAmount.currency) return reject("Currency mismatch")
        if (request.idempotencyKey != null && request.idempotencyKey in request.existingIdempotencyKeys) {
            return reject("Duplicate idempotency key")
        }
        if (request.cumulativeRefunded + request.requestedRefund > request.refundableAmount) {
            return reject("Refund exceeds refundable amount")
        }
        return PaymentPostingResult.Accepted(
            PaymentPostingBundle(
                payment = request.originalPayment,
                splits = emptyList(),
                history = emptyList(),
                transactionLedger = emptyList(),
                customerCreditMovements = emptyList(),
                updatedInvoiceState = null,
                syncMutationKey = request.idempotencyKey
            )
        )
    }

    fun validateAdvance(request: AdvancePostingRequest): PaymentPostingResult {
        if (!request.amount.isPositive()) return reject("Advance amount must be greater than zero")
        if (request.idempotencyKey != null && request.idempotencyKey in request.existingIdempotencyKeys) {
            return reject("Duplicate idempotency key")
        }
        return PaymentPostingResult.Accepted(
            PaymentPostingBundle(
                payment = null,
                splits = emptyList(),
                history = emptyList(),
                transactionLedger = emptyList(),
                customerCreditMovements = emptyList(),
                updatedInvoiceState = null,
                syncMutationKey = request.idempotencyKey
            )
        )
    }

    private fun reject(reason: String) = PaymentPostingResult.Rejected(reason)
}
