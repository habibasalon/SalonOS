package com.habiba.salonos.printer.receipt

sealed class ReceiptRenderResult {
    data class Success(val bytes: ByteArray) : ReceiptRenderResult() {
        override fun equals(other: Any?): Boolean {
            return other is Success && bytes.contentEquals(other.bytes)
        }

        override fun hashCode(): Int = bytes.contentHashCode()
    }

    data class Failure(val message: String) : ReceiptRenderResult()
}

interface ReceiptRenderer {
    fun render(receipt: Receipt, profile: PrinterProfile = PrinterProfile.RPP02N_MP210): ReceiptRenderResult
}
