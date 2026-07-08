package com.habiba.salonos.core.printer.receipt

object ReceiptFormatter {

    fun center(text: String): String {
        val maxChars = PrinterConstants.CHARACTERS_PER_LINE
        if (text.length >= maxChars) return truncate(text)
        
        val leftPad = (maxChars - text.length) / 2
        val rightPad = maxChars - text.length - leftPad
        return " ".repeat(leftPad) + text + " ".repeat(rightPad)
    }

    fun left(text: String): String {
        return pad(text, PrinterConstants.CHARACTERS_PER_LINE)
    }

    fun right(text: String): String {
        val maxChars = PrinterConstants.CHARACTERS_PER_LINE
        if (text.length >= maxChars) return truncate(text)
        return " ".repeat(maxChars - text.length) + text
    }

    fun twoColumn(left: String, right: String): String {
        val maxChars = PrinterConstants.CHARACTERS_PER_LINE
        if (left.length + right.length >= maxChars) {
            val leftTrunc = left.take(maxChars - right.length - 1)
            return "$leftTrunc $right"
        }
        val spaces = maxChars - left.length - right.length
        return left + " ".repeat(spaces) + right
    }

    fun threeColumn(a: String, b: String, c: String): String {
        val maxChars = PrinterConstants.CHARACTERS_PER_LINE
        val colWidth = maxChars / 3
        
        val col1 = a.padEnd(colWidth).take(colWidth)
        val col2 = b.padEnd(colWidth).take(colWidth)
        val col3 = c.padStart(maxChars - col1.length - col2.length).takeLast(maxChars - col1.length - col2.length)
        return col1 + col2 + col3
    }

    fun truncate(text: String): String {
        return text.take(PrinterConstants.CHARACTERS_PER_LINE)
    }

    fun pad(text: String, length: Int): String {
        return text.padEnd(length).take(length)
    }

    fun divider(): String {
        return Divider.STANDARD
    }

    fun blank(): String {
        return " ".repeat(PrinterConstants.CHARACTERS_PER_LINE)
    }
}
