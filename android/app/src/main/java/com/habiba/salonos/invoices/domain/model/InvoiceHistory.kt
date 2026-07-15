package com.habiba.salonos.invoices.domain.model

import java.time.LocalDateTime
import java.util.UUID

data class InvoiceHistory(
    val id: UUID,
    val invoiceId: UUID,
    val fieldChanged: String,
    val oldValue: String?,
    val newValue: String?,
    val changedBy: UUID,
    val timestamp: LocalDateTime
)
