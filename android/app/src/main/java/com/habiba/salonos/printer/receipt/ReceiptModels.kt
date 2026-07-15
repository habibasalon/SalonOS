package com.habiba.salonos.printer.receipt

import com.habiba.salonos.shared.domain.money.Money

enum class ReceiptType {
    SALE,
    PARTIAL_PAYMENT,
    ADVANCE_PAYMENT,
    REFUND
}

enum class ReceiptCopy {
    CUSTOMER,
    MERCHANT
}

data class ReceiptLine(
    val name: String,
    val amount: Money? = null,
    val quantity: Int = 1
)

data class ReceiptTotals(
    val invoiceTotal: Money,
    val receivedThisTransaction: Money,
    val paidToDate: Money,
    val remainingBalance: Money
)

data class ReceiptReference(
    val invoiceNumber: String?,
    val paymentNumber: String?,
    val originalPaymentNumber: String? = null
)

data class Receipt(
    val type: ReceiptType,
    val copy: ReceiptCopy,
    val duplicate: Boolean,
    val businessName: String,
    val issuedAtText: String,
    val reference: ReceiptReference,
    val lines: List<ReceiptLine>,
    val totals: ReceiptTotals,
    val footer: String
)

data class PrinterProfile(
    val charactersPerLine: Int,
    val paperWidthMm: Int,
    val encoding: String,
    val codePage: Int?,
    val cutterSupported: Boolean,
    val feedLinesAfterPrint: Int
) {
    companion object {
        val RPP02N_MP210 = PrinterProfile(
            charactersPerLine = 32,
            paperWidthMm = 58,
            encoding = "UTF-8",
            codePage = null,
            cutterSupported = false,
            feedLinesAfterPrint = 3
        )
    }
}
