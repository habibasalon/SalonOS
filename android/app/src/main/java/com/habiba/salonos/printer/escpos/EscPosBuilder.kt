package com.habiba.salonos.printer.escpos

import java.io.ByteArrayOutputStream

/**
 * Fluent builder for creating ESC/POS command sequences.
 */
class EscPosBuilder {
    private val output = ByteArrayOutputStream()

    fun initialize() = apply { output.write(EscPosCommands.INIT) }
    
    fun alignLeft() = apply { output.write(EscPosCommands.ALIGN_LEFT) }
    fun alignCenter() = apply { output.write(EscPosCommands.ALIGN_CENTER) }
    fun alignRight() = apply { output.write(EscPosCommands.ALIGN_RIGHT) }
    
    fun boldOn() = apply { output.write(EscPosCommands.BOLD_ON) }
    fun boldOff() = apply { output.write(EscPosCommands.BOLD_OFF) }
    
    fun largeText() = apply { output.write(EscPosCommands.TEXT_LARGE) }
    fun normalText() = apply { output.write(EscPosCommands.TEXT_NORMAL) }
    
    fun feedLines(n: Int) = apply { 
        repeat(n) { output.write(EscPosCommands.FEED_LINE) } 
    }
    
    fun text(str: String) = apply { 
        output.write(str.toByteArray(Charsets.UTF_8)) 
    }
    
    fun textLine(str: String) = apply { 
        text(str).feedLines(1) 
    }

    fun raw(bytes: ByteArray) = apply {
        output.write(bytes)
    }

    /**
     * Returns the accumulated byte array.
     */
    fun build(): ByteArray {
        return output.toByteArray()
    }
}
