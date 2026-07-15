package com.habiba.salonos.catalog.domain.model

import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

data class StockMovement(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val catalogItemId: UUID,
    val movementType: StockMovementType,
    val quantity: Int,
    val unitCost: Money?,
    val reason: String?,
    val referenceType: String?,
    val referenceId: String?,
    val createdAt: LocalDateTime,
    val createdBy: String?,
    val syncState: SyncStatus,
    val version: Long
)
