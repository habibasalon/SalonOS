package com.habiba.salonos.invoices.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.invoices.domain.model.TaxTarget
import java.util.UUID

@Entity(
    tableName = "invoice_taxes",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["invoiceId"]), Index(value = ["itemId"])]
)
data class InvoiceTaxEntity(
    @PrimaryKey
    val id: UUID,
    val target: TaxTarget,
    val invoiceId: UUID,
    val itemId: UUID?,
    val name: String,
    val rateBasisPoints: Int,
    
    val amountAmount: String,
    val amountCurrency: String
)
