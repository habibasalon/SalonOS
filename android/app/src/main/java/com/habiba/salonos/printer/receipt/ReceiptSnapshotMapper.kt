package com.habiba.salonos.printer.receipt

import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.payments.domain.model.PaymentAggregate
import com.habiba.salonos.settings.domain.model.BranchSettingsSnapshot
import com.habiba.salonos.settings.domain.model.withSettings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Maps persisted financial values to a receipt. It deliberately performs no arithmetic. */
class ReceiptSnapshotMapper {
    fun map(invoice: InvoiceAggregate, payment: PaymentAggregate, settings: BranchSettingsSnapshot? = null): ReceiptSnapshot {
        val financial = invoice.invoice
        val transaction = payment.payment
        require(transaction.invoiceId == financial.id.toString()) { "Payment does not belong to invoice" }
        val snapshot = ReceiptSnapshot(
            type = if (financial.remainingAmount.isZero()) ReceiptType.SALE else ReceiptType.PARTIAL_PAYMENT,
            businessName = "Habiba Salon",
            issuedAtText = Instant.ofEpochMilli(transaction.receivedAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
            invoiceNumber = financial.invoiceNumber,
            paymentNumber = transaction.paymentNumber,
            lines = invoice.items.map { ReceiptLine(it.name, it.lineTotal, it.quantity) },
            invoiceTotal = financial.grandTotal,
            receivedThisTransaction = transaction.totalAmount,
            paidToDate = financial.paidAmount,
            remainingBalance = financial.remainingAmount,
            footer = "Thank you",
        )
        return settings?.let { snapshot.withSettings(it) } ?: snapshot
    }
}
