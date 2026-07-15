package com.habiba.salonos.invoices.domain.model

enum class InvoiceStatus {
    DRAFT,
    PENDING_PAYMENT,
    PARTIALLY_PAID,
    PAID,
    VOID,
    REFUNDED,
    CANCELLED
}
