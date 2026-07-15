package com.habiba.salonos.invoices.domain.model

import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.appointments.domain.Appointment

data class InvoiceAggregate(
    val invoice: Invoice,
    val items: List<InvoiceItem>,
    val discounts: List<InvoiceDiscount>,
    val taxes: List<InvoiceTax>,
    val history: List<InvoiceHistory>,
    
    // Optional references fetched if needed
    val customer: Customer? = null,
    val appointment: Appointment? = null
    
    // Future: Payments
    // val payments: List<Payment> = emptyList()
)
