package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "customer_balance_ledger",
    indices = [
        Index(value = ["branchId", "customerId"]),
        Index(value = ["referenceId"]),
        Index(value = ["syncState"])
    ]
)
data class CustomerBalanceLedgerEntity(
    @PrimaryKey
    val id: String,
    val customerId: String,
    val type: String, // ADVANCE_DEPOSIT, LOYALTY_ADJUSTMENT, MANUAL_CREDIT, STORE_CREDIT, PROMOTIONAL_CREDIT, REFUND_CREDIT
    val amountMinor: Long,
    val currency: String,
    val referenceId: String?,
    val createdAt: Long,
    
    // Audit fields
    val createdBy: String,
    val deviceId: String,
    val branchId: String,
    val syncState: String,
    val version: Int
)
