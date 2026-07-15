package com.habiba.salonos.payments.domain.model

import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.shared.domain.money.Money

data class CustomerBalanceLedger(
    val id: String,
    val customerId: String,
    val type: CustomerBalanceType,
    val amount: Money,
    val referenceId: String?,
    val createdAt: Long,
    val createdBy: String,
    val deviceId: String,
    val branchId: String,
    val syncState: SyncStatus,
    val version: Int
)
