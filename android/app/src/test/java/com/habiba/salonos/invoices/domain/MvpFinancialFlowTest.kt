package com.habiba.salonos.invoices.domain

import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.domain.model.toInvoiceItemTypeOrNull
import com.habiba.salonos.invoices.domain.model.*
import com.habiba.salonos.invoices.domain.usecase.InvoiceCalculationEngine
import com.habiba.salonos.payments.domain.model.*
import com.habiba.salonos.printer.PrinterService
import com.habiba.salonos.printer.domain.*
import com.habiba.salonos.printer.receipt.*
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class MvpFinancialFlowTest {
    @Test fun `catalog service maps to invoice item and engine calculates total`() {
        assertEquals(InvoiceItemType.SERVICE, CatalogItemType.SERVICE.toInvoiceItemTypeOrNull())
        val aggregate = invoiceAggregate(Money.local(2500), Money.local(0), Money.local(2500))
        val calculated = InvoiceCalculationEngine().calculateTotals(aggregate, Money.BUSINESS_CURRENCY)
        assertEquals(Money.local(2500), calculated.invoice.grandTotal)
        assertEquals(Money.local(2500), calculated.invoice.remainingAmount)
    }

    @Test fun `receipt maps persisted invoice and payment values without recalculation`() {
        val invoice = invoiceAggregate(Money.local(2500), Money.local(1000), Money.local(1500))
        val payment = paymentAggregate(Money.local(1000), invoice.invoice.id)
        val receipt = ReceiptGenerator().generate(ReceiptSnapshotMapper().map(invoice, payment))
        assertEquals(ReceiptType.PARTIAL_PAYMENT, receipt.type)
        assertEquals(Money.local(2500), receipt.totals.invoiceTotal)
        assertEquals(Money.local(1000), receipt.totals.receivedThisTransaction)
        assertEquals(Money.local(1000), receipt.totals.paidToDate)
        assertEquals(Money.local(1500), receipt.totals.remainingBalance)
    }

    @Test fun `printer failure cannot change captured payment success`() = runTest {
        val invoice = invoiceAggregate(Money.local(2500), Money.local(1000), Money.local(1500))
        val payment = paymentAggregate(Money.local(1000), invoice.invoice.id)
        val receipt = ReceiptGenerator().generate(ReceiptSnapshotMapper().map(invoice, payment))
        val printer = PrinterService(DisconnectedPrinter, SilentLogger)
        val result = printer.printReceipt(receipt, EscPosReceiptRenderer(), PrinterProfile.RPP02N_MP210)
        assertTrue(result is PrintResult.Failure)
        assertEquals(PrintStage.CONNECTION_CHECK, (result as PrintResult.Failure).diagnostics?.stage)
        assertEquals(PaymentStatus.CAPTURED, payment.payment.status)
        assertEquals(Money.local(1000), payment.payment.totalAmount)
    }

    @Test fun `successful receipt print sends non-empty bytes to existing connection`() = runTest {
        val invoice = invoiceAggregate(Money.local(2500), Money.local(2500), Money.local(0))
        val payment = paymentAggregate(Money.local(2500), invoice.invoice.id)
        val receipt = ReceiptGenerator().generate(ReceiptSnapshotMapper().map(invoice, payment))
        val connection = RecordingPrinterConnection()
        val printer = PrinterService(connection, SilentLogger)

        val result = printer.printReceipt(receipt, EscPosReceiptRenderer(), PrinterProfile.RPP02N_MP210)

        assertTrue(result is PrintResult.Success)
        assertTrue(connection.lastBytes?.isNotEmpty() == true)
        assertEquals(1, connection.writeCount)
    }

    private fun invoiceAggregate(total: Money, paid: Money, remaining: Money): InvoiceAggregate {
        val id = UUID.randomUUID(); val now = LocalDateTime.now(); val user = UUID.randomUUID(); val zero = Money.local(0)
        val invoice = Invoice(id, "INV-1", UUID.randomUUID(), UUID.randomUUID(), null, user,
            if (remaining.isZero()) InvoiceStatus.PAID else if (paid.isPositive()) InvoiceStatus.PARTIALLY_PAID else InvoiceStatus.PENDING_PAYMENT,
            total, zero, zero, total, paid, remaining, now, now, null, user, user, SyncStatus.PENDING, null)
        return InvoiceAggregate(invoice, listOf(InvoiceItem(UUID.randomUUID(), id, InvoiceItemType.SERVICE, UUID.randomUUID(), "Haircut", 1, total, zero, zero, total, user, 45, null)), emptyList(), emptyList(), emptyList())
    }

    private fun paymentAggregate(amount: Money, invoiceId: UUID): PaymentAggregate {
        val id = "payment-1"; val payment = Payment(id, "PAY-1", invoiceId.toString(), null, "branch", amount, amount.currency, 10_000, 1,
            null, PaymentStatus.CAPTURED, id, createdAt = 1, updatedAt = 1, syncState = SyncStatus.PENDING, version = 1, createdBy = "user", updatedBy = "user", deviceId = "device")
        return PaymentAggregate(payment, listOf(PaymentSplit("split", id, PaymentMethod.CASH, amount, null, null, null, null, null, null)), emptyList())
    }
}

private object DisconnectedPrinter : PrinterConnection { override val isConnected = false; override suspend fun write(bytes: ByteArray) = Unit; override fun disconnect() = Unit }
private class RecordingPrinterConnection : PrinterConnection {
    override val isConnected = true
    var lastBytes: ByteArray? = null
    var writeCount: Int = 0
    override suspend fun write(bytes: ByteArray) {
        lastBytes = bytes
        writeCount += 1
    }
    override fun disconnect() = Unit
}
private object SilentLogger : PrinterLogger { override fun i(tag: String, msg: String) = Unit; override fun e(tag: String, msg: String, t: Throwable?) = Unit }
