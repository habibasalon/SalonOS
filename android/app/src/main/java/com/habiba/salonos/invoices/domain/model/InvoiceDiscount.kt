package com.habiba.salonos.invoices.domain.model

import com.habiba.salonos.shared.domain.money.Money
import java.util.UUID

data class InvoiceDiscount(
    val id: UUID,
    val target: DiscountTarget,
    val invoiceId: UUID,
    val itemId: UUID?,
    val type: String, // e.g., "PERCENTAGE", "FIXED", "PROMO_CODE"
    val value: Money,
    val reason: String?,
    val createdBy: UUID
)
