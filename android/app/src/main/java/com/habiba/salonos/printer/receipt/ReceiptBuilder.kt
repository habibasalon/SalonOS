package com.habiba.salonos.printer.receipt

import com.habiba.salonos.printer.escpos.EscPosBuilder
import com.habiba.salonos.invoices.domain.model.InvoiceAggregate
import com.habiba.salonos.shared.domain.money.MoneyFormatter
import java.time.format.DateTimeFormatter

class ReceiptBuilder {
    private val builder = EscPosBuilder().initialize()

    fun header(title: String) = apply {
        builder.alignCenter()
            .boldOn()
            .largeText()
            .textLine(title)
            .boldOff()
            .normalText()
    }

    fun subtitle(text: String) = apply {
        builder.alignCenter()
            .textLine(text)
    }

    fun business(name: String, address: String, phone: String) = apply {
        builder.alignCenter()
            .boldOn()
            .textLine(name)
            .boldOff()
            .textLine(address)
            .textLine(phone)
            .alignLeft()
    }

    fun customer(name: String) = apply {
        builder.alignLeft()
            .textLine("Customer: $name")
    }

    fun invoice(number: String, date: String) = apply {
        builder.alignLeft()
            .textLine(ReceiptFormatter.twoColumn("Invoice: $number", date))
    }

    fun item(name: String, price: String) = apply {
        builder.alignLeft()
            .textLine(ReceiptFormatter.twoColumn(name, price))
    }

    fun total(label: String, price: String) = apply {
        builder.alignLeft()
            .boldOn()
            .textLine(ReceiptFormatter.twoColumn(label, price))
            .boldOff()
    }

    fun footer(text: String) = apply {
        builder.alignCenter()
            .textLine(text)
            .alignLeft()
    }

    fun blankLine() = apply {
        builder.feedLines(PrinterConstants.DEFAULT_SPACING)
    }

    fun divider() = apply {
        builder.alignLeft()
            .textLine(ReceiptFormatter.divider())
    }

    fun feed(lines: Int) = apply {
        builder.feedLines(lines)
    }

    fun build(): ByteArray {
        builder.feedLines(PrinterConstants.DEFAULT_FEED_COUNT)
        return builder.build()
    }
    fun buildFromInvoice(
        aggregate: InvoiceAggregate,
        businessName: String,
        businessAddress: String,
        phone: String,
        footerText: String
    ): ByteArray {
        business(businessName, businessAddress, phone)
        blankLine()

        val dateStr = aggregate.invoice.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        invoice(aggregate.invoice.invoiceNumber, dateStr)
        blankLine()

        divider()
        aggregate.items.forEach { item ->
            val formattedPrice = MoneyFormatter.formatSimple(item.lineTotal)
            val qtyText = if (item.quantity > 1) "${item.name} x${item.quantity}" else item.name
            item(qtyText, formattedPrice)
        }
        divider()

        total("Subtotal", MoneyFormatter.formatSimple(aggregate.invoice.subtotal))
        if (!aggregate.invoice.discountTotal.isZero()) {
            item("Discount", "-" + MoneyFormatter.formatSimple(aggregate.invoice.discountTotal))
        }
        if (!aggregate.invoice.taxTotal.isZero()) {
            item("Tax", MoneyFormatter.formatSimple(aggregate.invoice.taxTotal))
        }
        divider()
        total("Total", MoneyFormatter.formatSimple(aggregate.invoice.grandTotal))
        
        blankLine()
        item("Paid", MoneyFormatter.formatSimple(aggregate.invoice.paidAmount))
        item("Remaining", MoneyFormatter.formatSimple(aggregate.invoice.remainingAmount))

        blankLine()
        footer(footerText)

        return build()
    }
}
