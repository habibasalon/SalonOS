package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "refund_items",
    foreignKeys = [
        ForeignKey(
            entity = RefundEntity::class,
            parentColumns = ["id"],
            childColumns = ["refundId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["refundId"]), Index(value = ["invoiceItemId"])]
)
data class RefundItemEntity(
    @PrimaryKey
    val id: String,
    val refundId: String,
    val invoiceItemId: String,
    val amountMinor: Long,
    val currency: String,
    val reason: String?
)
