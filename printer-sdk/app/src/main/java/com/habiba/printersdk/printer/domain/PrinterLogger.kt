package com.habiba.printersdk.printer.domain

/**
 * Interface for logging diagnostic information from the printer layer.
 */
interface PrinterLogger {
    fun i(tag: String, msg: String)
    fun e(tag: String, msg: String, t: Throwable? = null)
}
