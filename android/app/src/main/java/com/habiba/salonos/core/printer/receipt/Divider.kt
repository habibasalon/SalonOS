package com.habiba.salonos.core.printer.receipt

object Divider {
    val STANDARD = PrinterConstants.DIVIDER
    val DASHED = "-".repeat(PrinterConstants.CHARACTERS_PER_LINE)
    val EQUALS = "=".repeat(PrinterConstants.CHARACTERS_PER_LINE)
    val STARS = "*".repeat(PrinterConstants.CHARACTERS_PER_LINE)
}
