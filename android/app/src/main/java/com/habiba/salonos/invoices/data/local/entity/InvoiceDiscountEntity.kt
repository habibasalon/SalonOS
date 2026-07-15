package com.habiba.salonos.invoices.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.invoices.domain.model.DiscountTarget
import java.util.UUID

@Entity(
    tableName = "invoice_discounts",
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
data class InvoiceDiscountEntity(
    @PrimaryKey
    val id: UUID,
    val target: DiscountTarget,
    val invoiceId: UUID,
    val itemId: UUID?,
    val type: String,
    
    val valueAmount: String,
    val valueCurrency: String,
    
    val reason: String?,
    val createdBy: UUID
)
