package com.habiba.salonos.payments.domain.posting

import com.habiba.salonos.invoices.domain.model.InvoiceStatus
import com.habiba.salonos.payments.domain.model.Payment
import com.habiba.salonos.payments.domain.model.PaymentMethod
import com.habiba.salonos.payments.domain.model.PaymentSplit
import com.habiba.salonos.payments.domain.model.PaymentStatus
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentPostingEngineTest {
    private val engine = PaymentPostingEngine()

    @Test
    fun `accepts partial payment and transitions invoice to partially paid`() {
        val result = engine.validatePayment(
            request(total = Money.local(400), balance = Money.local(1000), splits = listOf(split(Money.local(400))))
        )
        assertTrue(result is PaymentPostingResult.Accepted)
        assertTrue((result as PaymentPostingResult.Accepted).bundle.updatedInvoiceState?.status == InvoiceStatus.PARTIALLY_PAID)
    }

    @Test
    fun `accepts full payment and transitions invoice to paid`() {
        val result = engine.validatePayment(
            request(total = Money.local(1000), balance = Money.local(1000), splits = listOf(split(Money.local(1000))))
        )
        assertTrue(result is PaymentPostingResult.Accepted)
        assertTrue((result as PaymentPostingResult.Accepted).bundle.updatedInvoiceState?.status == InvoiceStatus.PAID)
    }

    @Test
    fun `rejects split mismatch`() {
        val result = engine.validatePayment(
            request(total = Money.local(500), balance = Money.local(1000), splits = listOf(split(Money.local(400))))
        )
        assertTrue(result is PaymentPostingResult.Rejected)
    }

    @Test
    fun `rejects overpayment`() {
        val result = engine.validatePayment(
            request(total = Money.local(1100), balance = Money.local(1000), splits = listOf(split(Money.local(1100))))
        )
        assertTrue(result is PaymentPostingResult.Rejected)
    }

    @Test
    fun `rejects currency mismatch`() {
        val result = engine.validatePayment(
            request(total = Money.fromMinor(100, CurrencyCode.USD), balance = Money.local(100), splits = listOf(split(Money.fromMinor(100, CurrencyCode.USD))))
        )
        assertTrue(result is PaymentPostingResult.Rejected)
    }

    @Test
    fun `rejects duplicate idempotency key`() {
        val result = engine.validatePayment(
            request(total = Money.local(100), balance = Money.local(100), splits = listOf(split(Money.local(100))), existingKeys = setOf("k1"))
        )
        assertTrue(result is PaymentPostingResult.Rejected)
    }

    @Test
    fun `accepts refund within limit and rejects refund exceeding cumulative limit`() {
        val payment = payment(Money.local(1000))
        assertTrue(engine.validateRefund(refundRequest(payment, Money.local(200), Money.local(100))) is PaymentPostingResult.Accepted)
        assertTrue(engine.validateRefund(refundRequest(payment, Money.local(950), Money.local(100))) is PaymentPostingResult.Rejected)
    }

    @Test
    fun `accepts advance deposit`() {
        assertTrue(engine.validateAdvance(AdvancePostingRequest("customer", Money.local(500), "a1")) is PaymentPostingResult.Accepted)
    }

    private fun request(
        total: Money,
        balance: Money,
        splits: List<PaymentSplit>,
        existingKeys: Set<String> = emptySet()
    ) = PaymentPostingRequest(
        invoiceId = "invoice",
        invoiceStatus = InvoiceStatus.PENDING_PAYMENT,
        invoiceBalance = balance,
        requestedTotal = total,
        splits = splits,
        idempotencyKey = "k1",
        existingIdempotencyKeys = existingKeys
    )

    private fun split(amount: Money) = PaymentSplit("", "", PaymentMethod.CASH, amount, null, null, null, null, null, null)

    private fun refundRequest(payment: Payment, requested: Money, cumulative: Money) = RefundPostingRequest(
        originalPayment = payment,
        refundableAmount = payment.totalAmount,
        requestedRefund = requested,
        cumulativeRefunded = cumulative,
        items = emptyList(),
        idempotencyKey = "r1"
    )

    private fun payment(total: Money) = Payment(
        id = "payment",
        paymentNumber = "PAY-1",
        invoiceId = "invoice",
        customerId = "customer",
        branchId = "branch",
        totalAmount = total,
        currency = total.currency,
        exchangeRateBasisPoints = 10_000,
        receivedAt = 1,
        notes = null,
        status = PaymentStatus.CAPTURED,
        receiptId = null,
        createdAt = 1,
        updatedAt = 1,
        syncState = SyncStatus.PENDING,
        version = 1,
        createdBy = "user",
        updatedBy = "user",
        deviceId = "device"
    )
}
