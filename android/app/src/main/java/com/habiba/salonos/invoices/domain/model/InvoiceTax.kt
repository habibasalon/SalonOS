package com.habiba.salonos.invoices.domain.model

import com.habiba.salonos.shared.domain.money.Money
import java.util.UUID

data class InvoiceTax(
    val id: UUID,
    val target: TaxTarget,
    val invoiceId: UUID,
    val itemId: UUID?,
    val name: String,
    val rateBasisPoints: Int,
    val amount: Money
)
