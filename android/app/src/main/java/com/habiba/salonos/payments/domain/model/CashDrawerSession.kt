package com.habiba.salonos.payments.domain.model

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.shared.domain.money.Money

data class CashDrawerSession(
    val id: String,
    val branchId: String,
    val deviceId: String,
    val openingBalance: Money,
    val openedAt: Long,
    val openedBy: String,
    val closedAt: Long?,
    val closedBy: String?,
    val status: CashDrawerStatus,
    val syncState: SyncStatus,
    val version: Int
)
