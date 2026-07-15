package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaction_ledger",
    indices = [Index(value = ["branchId"]), Index(value = ["entityType", "entityId"]), Index(value = ["syncState"])]
)
data class TransactionLedgerEntity(
    @PrimaryKey
    val id: String,
    val branchId: String,
    val entityType: String, // PAYMENT, REFUND, ADJUSTMENT
    val entityId: String,
    val type: String, // CREDIT, DEBIT
    val amountMinor: Long,
    val currency: String,
    val createdAt: Long,
    
    // Audit fields
    val createdBy: String,
    val deviceId: String,
    val syncState: String,
    val version: Int
)
