package com.habiba.salonos.payments.domain.model

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.shared.domain.money.Money

data class TransactionLedger(
    val id: String,
    val branchId: String,
    val entityType: EntityType,
    val entityId: String,
    val type: TransactionType,
    val amount: Money,
    val createdAt: Long,
    val createdBy: String,
    val deviceId: String,
    val syncState: SyncStatus,
    val version: Int
)
