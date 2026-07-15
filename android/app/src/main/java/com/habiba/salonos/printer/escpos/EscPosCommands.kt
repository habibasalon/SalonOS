package com.habiba.salonos.printer.escpos

/**
 * Standard ESC/POS hex codes.
 */
object EscPosCommands {
    val INIT = byteArrayOf(0x1B, 0x40)
    
    val ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    val ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    val ALIGN_RIGHT = byteArrayOf(0x1B, 0x61, 0x02)
    
    val BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    val BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    
    val TEXT_LARGE = byteArrayOf(0x1D, 0x21, 0x11)
    val TEXT_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)
    
    val FEED_LINE = byteArrayOf(0x0A)
    val CUT_FULL = byteArrayOf(0x1D, 0x56, 0x00)
}
