package com.habiba.salonos.printer.receipt

import com.habiba.salonos.printer.escpos.EscPosCommands
import com.habiba.salonos.shared.domain.money.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EscPosReceiptRendererTest {
    private val renderer = EscPosReceiptRenderer()

    @Test
    fun `formats configurable width row without negative take`() {
        assertEquals(32, renderer.row("Very long service name that wraps", "Rs1000", 32).length)
    }

    @Test
    fun `wraps long item names`() {
        assertTrue(renderer.wrappedRows("A very very long service name", "Rs10", 16).size > 1)
    }

    @Test
    fun `renders partial payment values distinctly`() {
        val result = renderer.render(receipt(ReceiptType.PARTIAL_PAYMENT), PrinterProfile.RPP02N_MP210)
        assertTrue(result is ReceiptRenderResult.Success)
        val text = String((result as ReceiptRenderResult.Success).bytes)
        assertTrue(text.contains("Invoice total"))
        assertTrue(text.contains("Received"))
        assertTrue(text.contains("Paid to date"))
        assertTrue(text.contains("Remaining"))
    }

    @Test
    fun `marks duplicate receipts`() {
        val result = renderer.render(receipt(ReceiptType.SALE, duplicate = true), PrinterProfile.RPP02N_MP210)
        val text = String((result as ReceiptRenderResult.Success).bytes)
        assertTrue(text.contains("DUPLICATE"))
    }

    @Test
    fun `default profile does not cut paper`() {
        val result = renderer.render(receipt(ReceiptType.SALE), PrinterProfile.RPP02N_MP210)
        val bytes = (result as ReceiptRenderResult.Success).bytes
        assertFalse(bytes.toList().windowed(EscPosCommands.CUT_FULL.size).any { window -> window == EscPosCommands.CUT_FULL.toList() })
    }

    private fun receipt(type: ReceiptType, duplicate: Boolean = false): Receipt {
        val money = Money.local(1000)
        return Receipt(
            type = type,
            copy = ReceiptCopy.CUSTOMER,
            duplicate = duplicate,
            businessName = "Habiba Salon",
            issuedAtText = "2026-07-12",
            reference = ReceiptReference("INV-1", "PAY-1", if (type == ReceiptType.REFUND) "PAY-0" else null),
            lines = listOf(ReceiptLine("Hair service with long name", money)),
            totals = ReceiptTotals(money, Money.local(400), Money.local(400), Money.local(600)),
            footer = "Thank you"
        )
    }
}
