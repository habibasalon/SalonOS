package com.habiba.salonos.printer.receipt

import com.habiba.salonos.printer.escpos.EscPosBuilder
import com.habiba.salonos.printer.escpos.EscPosCommands
import com.habiba.salonos.shared.domain.money.MoneyFormatter

class EscPosReceiptRenderer : ReceiptRenderer {
    override fun render(receipt: Receipt, profile: PrinterProfile): ReceiptRenderResult {
        return try {
            val builder = EscPosBuilder().initialize()
            builder.alignCenter().boldOn().textLine(receipt.businessName).boldOff()
            if (receipt.duplicate) builder.textLine("*** DUPLICATE ***")
            builder.textLine("${receipt.copy.name} COPY")
            builder.textLine(receipt.issuedAtText)
            builder.alignLeft()
            builder.textLine("-".repeat(profile.charactersPerLine))
            receipt.reference.invoiceNumber?.let { builder.textLine(row("Invoice", it, profile.charactersPerLine)) }
            receipt.reference.paymentNumber?.let { builder.textLine(row("Payment", it, profile.charactersPerLine)) }
            receipt.reference.originalPaymentNumber?.let { builder.textLine(row("Original", it, profile.charactersPerLine)) }
            builder.textLine("-".repeat(profile.charactersPerLine))
            receipt.lines.forEach { line ->
                val left = if (line.quantity > 1) "${line.name} x${line.quantity}" else line.name
                val right = line.amount?.let { MoneyFormatter.formatSimple(it) }.orEmpty()
                wrappedRows(left, right, profile.charactersPerLine).forEach { builder.textLine(it) }
            }
            builder.textLine("-".repeat(profile.charactersPerLine))
            builder.textLine(row("Invoice total", MoneyFormatter.formatSimple(receipt.totals.invoiceTotal), profile.charactersPerLine))
            builder.textLine(row("Received", MoneyFormatter.formatSimple(receipt.totals.receivedThisTransaction), profile.charactersPerLine))
            builder.textLine(row("Paid to date", MoneyFormatter.formatSimple(receipt.totals.paidToDate), profile.charactersPerLine))
            builder.textLine(row("Remaining", MoneyFormatter.formatSimple(receipt.totals.remainingBalance), profile.charactersPerLine))
            builder.alignCenter().textLine(receipt.footer)
            builder.feedLines(profile.feedLinesAfterPrint)
            if (profile.cutterSupported) builder.raw(EscPosCommands.CUT_FULL)
            ReceiptRenderResult.Success(builder.build())
        } catch (e: Exception) {
            ReceiptRenderResult.Failure(e.message ?: "Receipt render failed")
        }
    }

    internal fun row(left: String, right: String, width: Int): String {
        if (right.length >= width) return right.takeLast(width)
        val leftWidth = width - right.length - 1
        val safeLeft = left.take(leftWidth.coerceAtLeast(0))
        val spaces = (width - safeLeft.length - right.length).coerceAtLeast(1)
        return safeLeft + " ".repeat(spaces) + right
    }

    internal fun wrappedRows(left: String, right: String, width: Int): List<String> {
        if (left.isBlank() && right.isBlank()) return listOf(" ".repeat(width))
        val rightWidth = right.length.coerceAtMost(width / 2)
        val leftWidth = (width - rightWidth - 1).coerceAtLeast(1)
        val chunks = left.chunked(leftWidth).ifEmpty { listOf("") }
        return chunks.mapIndexed { index, chunk ->
            if (index == 0) row(chunk, right, width) else chunk.take(width)
        }
    }
}
