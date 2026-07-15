package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_splits",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["paymentId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["paymentId"]),
        Index(value = ["method"]),
        Index(value = ["gatewayTransactionId"], unique = true)
    ]
)
data class PaymentSplitEntity(
    @PrimaryKey
    val id: String,
    val paymentId: String,
    val method: String,
    val amountMinor: Long,
    val currency: String,
    val referenceNumber: String?,
    val approvalCode: String?,
    val gatewayResponse: String?,
    val terminalId: String?,
    val paymentGateway: String?,
    val gatewayTransactionId: String?
)
