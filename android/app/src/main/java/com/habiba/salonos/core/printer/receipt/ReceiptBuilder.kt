package com.habiba.salonos.core.printer.receipt

import com.habiba.salonos.core.printer.escpos.EscPosBuilder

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
}
