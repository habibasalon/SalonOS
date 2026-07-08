package com.habiba.salonos.core.printer

import android.util.Log
import com.habiba.salonos.core.printer.domain.PrinterLogger

class DefaultPrinterLogger : PrinterLogger {
    override fun i(tag: String, msg: String) {
        Log.i(tag, msg)
    }

    override fun e(tag: String, msg: String, t: Throwable?) {
        if (t != null) {
            Log.e(tag, msg, t)
        } else {
            Log.e(tag, msg)
        }
    }
}
