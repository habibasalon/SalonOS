package com.habiba.printersdk.printer

import com.habiba.printersdk.printer.domain.PrintResult
import com.habiba.printersdk.printer.domain.PrinterConnection
import com.habiba.printersdk.printer.domain.PrinterError
import com.habiba.printersdk.printer.domain.PrinterLogger
import com.habiba.printersdk.printer.escpos.EscPosBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
        val payload = com.habiba.printersdk.printer.receipt.ReceiptBuilder()
            .header("HABIBA SALON")
            .subtitle("HELLO HABIBA")
            .blankLine()
            .subtitle("Printer Connected Successfully")
            .blankLine()
            .footer("Thank You")
            .build()
            
        return sendPrintJob(payload)
    }

    private suspend fun sendPrintJob(bytes: ByteArray): PrintResult = withContext(Dispatchers.IO) {
        if (!printerConnection.isConnected) {
            logger.e(TAG, "Print failed: No connection")
            return@withContext PrintResult.Failure(PrinterError.NoConnection)
        }
        
        val startTime = System.currentTimeMillis()
        try {
            printerConnection.write(bytes)
            val duration = System.currentTimeMillis() - startTime
            logger.i(TAG, "Print successful: ${bytes.size} bytes sent in ${duration}ms")
            PrintResult.Success
        } catch (e: java.net.SocketTimeoutException) {
            logger.e(TAG, "Print failed: Timeout", e)
            PrintResult.Failure(PrinterError.Timeout)
        } catch (e: IOException) {
            logger.e(TAG, "Print failed: IO Error", e)
            PrintResult.Failure(PrinterError.IoError(e))
        } catch (e: Exception) {
            logger.e(TAG, "Print failed: Unknown Error", e)
            PrintResult.Failure(PrinterError.IoError(IOException(e)))
        }
    }
}
