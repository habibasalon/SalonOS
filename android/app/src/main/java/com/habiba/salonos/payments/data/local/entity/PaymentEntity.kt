package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    indices = [
        Index(value = ["branchId", "paymentNumber"], unique = true),
        Index(value = ["invoiceId", "customerId", "receivedAt", "status"]),
        Index(value = ["receivedAt"]),
        Index(value = ["status"]),
        Index(value = ["branchId"]),
        Index(value = ["syncState"]),
        Index(value = ["deletedAt"])
    ]
)
data class PaymentEntity(
    @PrimaryKey
    val id: String,
    val paymentNumber: String,
    val invoiceId: String?,
    val customerId: String?,
    val branchId: String,
    val totalAmountMinor: Long,
    val currency: String,
    val exchangeRateBasisPoints: Int,
    val receivedAt: Long,
    val notes: String?,
    val status: String,
    val receiptId: String?,
    
    // Future-proof nullable fields
    val tipAmountMinor: Long?,
    val serviceChargeMinor: Long?,
    val cashbackMinor: Long?,
    val exchangeFeeMinor: Long?,
    val promotionId: String?,
    val couponId: String?,
    val membershipId: String?,
    val loyaltyTransactionId: String?,
    val offlineTransactionId: String?,
    val reconciliationBatchId: String?,
    val bankSettlementDate: Long?,

    // Audit fields
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val syncState: String,
    val version: Int,
    val createdBy: String,
    val updatedBy: String,
    val approvedBy: String?,
    val deviceId: String
)
