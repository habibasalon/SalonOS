package com.habiba.salonos.invoices.domain.generator

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class LocalInvoiceNumberGenerator : InvoiceNumberGenerator {
    
    private val mutex = Mutex()
    // In a real app, this would query the local DB for the latest sequence
    private var currentSequence = 0

    override suspend fun generateNextNumber(): String = mutex.withLock {
        currentSequence++
        val datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val sequencePart = currentSequence.toString().padStart(4, '0')
        return "INV-$datePart-$sequencePart"
    }
}
