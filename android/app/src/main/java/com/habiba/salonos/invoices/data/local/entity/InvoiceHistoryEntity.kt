package com.habiba.salonos.invoices.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "invoice_history",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["invoiceId"])]
)
data class InvoiceHistoryEntity(
    @PrimaryKey
    val id: UUID,
    val invoiceId: UUID,
    val fieldChanged: String,
    val oldValue: String?,
    val newValue: String?,
    val changedBy: UUID,
    val timestamp: LocalDateTime
)
