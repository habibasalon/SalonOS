package com.habiba.salonos.invoices.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.invoices.domain.model.InvoiceItemType
import java.util.UUID

@Entity(
    tableName = "invoice_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["invoiceId"]), Index(value = ["referenceId"])]
)
data class InvoiceItemEntity(
    @PrimaryKey
    val id: UUID,
    val invoiceId: UUID,
    val type: InvoiceItemType,
    val referenceId: UUID,
    val name: String,
    val quantity: Int,
    
    val unitPriceAmount: String,
    val unitPriceCurrency: String,
    
    val discountAmount: String,
    val discountCurrency: String,
    
    val taxAmount: String,
    val taxCurrency: String,
    
    val lineTotalAmount: String,
    val lineTotalCurrency: String,
    
    val employeeId: UUID?,
    val duration: Int?,
    val notes: String?
)
