package com.habiba.salonos.core.printer.domain

/**
 * Interface for logging diagnostic information from the printer layer.
 */
interface PrinterLogger {
    fun i(tag: String, msg: String)
    fun e(tag: String, msg: String, t: Throwable? = null)
}
