package com.habiba.salonos.catalog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

@Entity(
    tableName = "catalog_items",
    foreignKeys = [
        ForeignKey(
            entity = CatalogCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["organizationId"]),
        Index(value = ["branchId"]),
        Index(value = ["type"]),
        Index(value = ["categoryId"]),
        Index(value = ["sku"]),
        Index(value = ["barcode"]),
        Index(value = ["name"]),
        Index(value = ["status"]),
        Index(value = ["syncState"]),
        Index(value = ["deletedAt"])
    ]
)
data class CatalogItemEntity(
    @PrimaryKey val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val type: CatalogItemType,
    val categoryId: UUID?,
    val sku: String?,
    val barcode: String?,
    val name: String,
    val description: String?,
    val status: CatalogItemStatus,
    val basePriceMinor: Long,
    val basePriceCurrency: String,
    val costPriceMinor: Long?,
    val costPriceCurrency: String?,
    val taxable: Boolean,
    val taxRateBasisPoints: Int,
    val durationMinutes: Int?,
    val requiresAppointment: Boolean,
    val requiresStaff: Boolean,
    val trackInventory: Boolean,
    val stockQuantity: Int,
    val lowStockThreshold: Int?,
    val unit: String?,
    val brand: String?,
    val supplierName: String?,
    val commissionEligible: Boolean,
    val commissionRateBasisPoints: Int?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val deletedAt: LocalDateTime?,
    val createdBy: String?,
    val updatedBy: String?,
    val syncState: SyncStatus,
    val version: Long
)
