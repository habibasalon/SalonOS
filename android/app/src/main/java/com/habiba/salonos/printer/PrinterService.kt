package com.habiba.salonos.printer

import com.habiba.salonos.printer.domain.PrintResult
import com.habiba.salonos.printer.domain.PrintFailureDiagnostics
import com.habiba.salonos.printer.domain.PrintStage
import com.habiba.salonos.printer.domain.PrinterConnection
import com.habiba.salonos.printer.domain.PrinterError
import com.habiba.salonos.printer.domain.PrinterLogger
import com.habiba.salonos.printer.escpos.EscPosBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.habiba.salonos.printer.receipt.PrinterProfile
import com.habiba.salonos.printer.receipt.Receipt
import com.habiba.salonos.printer.receipt.ReceiptRenderResult
import com.habiba.salonos.printer.receipt.ReceiptRenderer
import java.io.IOException

class PrinterService(
    private val printerConnection: PrinterConnection,
    private val logger: PrinterLogger
) {
    private val TAG = "PrinterService"

    /**
     * Builds and sends the standard test receipt.
     */
    suspend fun printTestReceipt(): PrintResult {
        val payload = com.habiba.salonos.printer.receipt.ReceiptBuilder()
            .header("HABIBA SALON")
            .subtitle("HELLO HABIBA")
            .blankLine()
            .subtitle("Printer Connected Successfully")
            .blankLine()
            .footer("Thank You")
            .build()
            
        return sendPrintJob(payload)
    }

    suspend fun printReceipt(receipt: Receipt, renderer: ReceiptRenderer, profile: PrinterProfile): PrintResult {
        return when (val rendered = renderer.render(receipt, profile)) {
            is ReceiptRenderResult.Success -> sendPrintJob(rendered.bytes, profile)
            is ReceiptRenderResult.Failure -> {
                val exception = IOException(rendered.message)
                val diagnostics = diagnostics(
                    stage = PrintStage.RENDERING,
                    exception = exception,
                    connected = printerConnection.isConnected,
                    profile = profile,
                    byteCount = null
                )
                logFailure(diagnostics, exception)
                PrintResult.Failure(PrinterError.IoError(exception), diagnostics)
            }
        }
    }

    private suspend fun sendPrintJob(bytes: ByteArray, profile: PrinterProfile = PrinterProfile.RPP02N_MP210): PrintResult = withContext(Dispatchers.IO) {
        if (bytes.isEmpty()) {
            val exception = IOException("Rendered receipt bytes are empty")
            val diagnostics = diagnostics(
                stage = PrintStage.RENDERING,
                exception = exception,
                connected = printerConnection.isConnected,
                profile = profile,
                byteCount = 0
            )
            logFailure(diagnostics, exception)
            return@withContext PrintResult.Failure(PrinterError.IoError(exception), diagnostics)
        }

        if (!printerConnection.isConnected) {
            val diagnostics = diagnostics(
                stage = PrintStage.CONNECTION_CHECK,
                exception = null,
                connected = false,
                profile = profile,
                byteCount = bytes.size
            )
            logFailure(diagnostics, null)
            return@withContext PrintResult.Failure(PrinterError.NoConnection, diagnostics)
        }
        
        val startTime = System.currentTimeMillis()
        try {
            printerConnection.write(bytes)
            val duration = System.currentTimeMillis() - startTime
            logger.i(TAG, "Print successful: ${bytes.size} bytes sent in ${duration}ms")
            PrintResult.Success
        } catch (e: java.net.SocketTimeoutException) {
            val diagnostics = diagnostics(PrintStage.SOCKET_WRITE, e, printerConnection.isConnected, profile, bytes.size)
            logFailure(diagnostics, e)
            PrintResult.Failure(PrinterError.Timeout, diagnostics)
        } catch (e: IOException) {
            val diagnostics = diagnostics(PrintStage.SOCKET_WRITE, e, printerConnection.isConnected, profile, bytes.size)
            logFailure(diagnostics, e)
            PrintResult.Failure(PrinterError.IoError(e), diagnostics)
        } catch (e: Exception) {
            val ioException = IOException(e)
            val diagnostics = diagnostics(PrintStage.SOCKET_WRITE, e, printerConnection.isConnected, profile, bytes.size)
            logFailure(diagnostics, e)
            PrintResult.Failure(PrinterError.IoError(ioException), diagnostics)
        }
    }

    private fun diagnostics(
        stage: PrintStage,
        exception: Throwable?,
        connected: Boolean,
        profile: PrinterProfile,
        byteCount: Int?
    ): PrintFailureDiagnostics = PrintFailureDiagnostics(
        stage = stage,
        exceptionType = exception?.javaClass?.simpleName,
        safeMessage = when (stage) {
            PrintStage.RENDERING -> "Receipt could not be prepared for printing."
            PrintStage.CONNECTION_CHECK -> "Printer is not connected."
            PrintStage.SOCKET_WRITE -> "Receipt could not be sent to printer."
        },
        connected = connected,
        printerProfileName = profileName(profile),
        byteCount = byteCount
    )

    private fun logFailure(diagnostics: PrintFailureDiagnostics, throwable: Throwable?) {
        logger.e(
            TAG,
            "Print failed: stage=${diagnostics.stage}, exception=${diagnostics.exceptionType ?: "none"}, " +
                "connected=${diagnostics.connected}, profile=${diagnostics.printerProfileName}, " +
                "byteCount=${diagnostics.byteCount ?: "unknown"}, message=${diagnostics.safeMessage}",
            throwable
        )
    }

    private fun profileName(profile: PrinterProfile): String {
        return "${profile.paperWidthMm}mm/${profile.charactersPerLine}col/cutter=${profile.cutterSupported}"
    }
}
