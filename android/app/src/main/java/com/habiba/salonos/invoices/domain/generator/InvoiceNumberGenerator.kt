package com.habiba.salonos.invoices.domain.generator

interface InvoiceNumberGenerator {
    suspend fun generateNextNumber(): String
}
