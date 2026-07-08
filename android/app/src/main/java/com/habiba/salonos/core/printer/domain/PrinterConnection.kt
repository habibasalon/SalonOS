package com.habiba.salonos.core.printer.domain

/**
 * Abstraction over a printer connection, hiding the underlying socket implementation.
 */
interface PrinterConnection {
    /**
     * True if the underlying socket is currently connected.
     */
    val isConnected: Boolean

    /**
     * Writes the given byte array to the printer.
     * Must be safe to call off the main thread.
     * 
     * @throws java.io.IOException if the write fails
     */
    suspend fun write(bytes: ByteArray)

    /**
     * Closes the connection.
     */
    fun disconnect()
}
