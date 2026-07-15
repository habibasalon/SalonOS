package com.habiba.salonos.payments.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cash_drawer_sessions",
    indices = [Index(value = ["branchId"]), Index(value = ["deviceId"]), Index(value = ["syncState"])]
)
data class CashDrawerSessionEntity(
    @PrimaryKey
    val id: String,
    val branchId: String,
    val deviceId: String,
    val openingBalanceMinor: Long,
    val currency: String,
    val openedAt: Long,
    val openedBy: String,
    val closedAt: Long?,
    val closedBy: String?,
    val status: String,
    
    // Audit fields
    val syncState: String,
    val version: Int
)
