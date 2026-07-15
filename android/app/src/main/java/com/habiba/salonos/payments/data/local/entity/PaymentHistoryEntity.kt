package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_history",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["paymentId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index(value = ["paymentId"])]
)
data class PaymentHistoryEntity(
    @PrimaryKey
    val id: String,
    val paymentId: String,
    val fieldName: String,
    val oldValue: String?,
    val newValue: String?,
    val timestamp: Long,
    
    // Audit fields
    val changedBy: String,
    val deviceId: String,
    val branchId: String,
    val syncState: String,
    val version: Int
)
