package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "refunds",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["paymentId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["branchId", "refundNumber"], unique = true),
        Index(value = ["paymentId"]),
        Index(value = ["invoiceId"]),
        Index(value = ["createdAt"]),
        Index(value = ["status"]),
        Index(value = ["branchId"]),
        Index(value = ["syncState"])
    ]
)
data class RefundEntity(
    @PrimaryKey
    val id: String,
    val refundNumber: String,
    val invoiceId: String?,
    val paymentId: String?,
    val totalAmountMinor: Long,
    val currency: String,
    val reason: String?,
    val status: String,
    val createdAt: Long,
    
    // Audit fields
    val createdBy: String,
    val deviceId: String,
    val branchId: String,
    val syncState: String,
    val version: Int
)
