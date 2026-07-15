package com.habiba.salonos.catalog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.catalog.domain.model.StockMovementType
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "stock_movements",
    foreignKeys = [
        ForeignKey(
            entity = CatalogItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["catalogItemId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["organizationId"]),
        Index(value = ["branchId"]),
        Index(value = ["catalogItemId"]),
        Index(value = ["createdAt"]),
        Index(value = ["movementType"]),
        Index(value = ["syncState"])
    ]
)
data class StockMovementEntity(
    @PrimaryKey val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val catalogItemId: UUID,
    val movementType: StockMovementType,
    val quantity: Int,
    val unitCostMinor: Long?,
    val unitCostCurrency: String?,
    val reason: String?,
    val referenceType: String?,
    val referenceId: String?,
    val createdAt: LocalDateTime,
    val createdBy: String?,
    val syncState: SyncStatus,
    val version: Long
)
