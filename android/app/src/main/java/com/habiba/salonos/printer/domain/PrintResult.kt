package com.habiba.salonos.printer.domain

sealed class PrintResult {
    data object Success : PrintResult()
    data class Failure(
        val error: PrinterError,
        val diagnostics: PrintFailureDiagnostics? = null
    ) : PrintResult()
}

sealed class PrinterError {
    data object NoConnection : PrinterError()
    data object Timeout : PrinterError()
    data class IoError(val cause: Throwable) : PrinterError()
}

enum class PrintStage {
    RENDERING,
    CONNECTION_CHECK,
    SOCKET_WRITE
}

data class PrintFailureDiagnostics(
    val stage: PrintStage,
    val exceptionType: String?,
    val safeMessage: String,
    val connected: Boolean,
    val printerProfileName: String,
    val byteCount: Int?
)
