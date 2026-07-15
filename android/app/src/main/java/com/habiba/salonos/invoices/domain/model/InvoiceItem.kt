package com.habiba.salonos.invoices.domain.model

import com.habiba.salonos.shared.domain.money.Money
import java.util.UUID

data class InvoiceItem(
    val id: UUID,
    val invoiceId: UUID,
    val type: InvoiceItemType,
    val referenceId: UUID,
    val name: String,
    val quantity: Int,
    val unitPrice: Money,
    val discount: Money,
    val tax: Money,
    val lineTotal: Money,
    val employeeId: UUID?,
    val duration: Int?, // in minutes, useful for services
    val notes: String?
)
