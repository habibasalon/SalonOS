package com.habiba.printersdk.printer.domain

sealed class PrintResult {
    data object Success : PrintResult()
    data class Failure(val error: PrinterError) : PrintResult()
}

sealed class PrinterError {
    data object NoConnection : PrinterError()
    data object Timeout : PrinterError()
    data class IoError(val cause: Throwable) : PrinterError()
}
