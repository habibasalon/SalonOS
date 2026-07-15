package com.habiba.salonos.printer.receipt

import com.habiba.salonos.shared.domain.money.Money

data class ReceiptSnapshot(
    val type: ReceiptType,
    val copy: ReceiptCopy = ReceiptCopy.CUSTOMER,
    val duplicate: Boolean = false,
    val businessName: String,
    val issuedAtText: String,
    val invoiceNumber: String?,
    val paymentNumber: String?,
    val originalPaymentNumber: String? = null,
    val lines: List<ReceiptLine>,
    val invoiceTotal: Money,
    val receivedThisTransaction: Money,
    val paidToDate: Money,
    val remainingBalance: Money,
    val footer: String
)

class ReceiptGenerator {
    fun generate(snapshot: ReceiptSnapshot): Receipt {
        return Receipt(
            type = snapshot.type,
            copy = snapshot.copy,
            duplicate = snapshot.duplicate,
            businessName = snapshot.businessName,
            issuedAtText = snapshot.issuedAtText,
            reference = ReceiptReference(
                invoiceNumber = snapshot.invoiceNumber,
                paymentNumber = snapshot.paymentNumber,
                originalPaymentNumber = snapshot.originalPaymentNumber
            ),
            lines = snapshot.lines,
            totals = ReceiptTotals(
                invoiceTotal = snapshot.invoiceTotal,
                receivedThisTransaction = snapshot.receivedThisTransaction,
                paidToDate = snapshot.paidToDate,
                remainingBalance = snapshot.remainingBalance
            ),
            footer = snapshot.footer
        )
    }
}
