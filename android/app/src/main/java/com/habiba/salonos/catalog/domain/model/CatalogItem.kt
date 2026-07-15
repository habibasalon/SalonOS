package com.habiba.salonos.catalog.domain.model

import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import java.time.LocalDateTime
import java.util.UUID

data class CatalogItem(
    val id: UUID,
    val organizationId: String,
    val branchId: UUID,
    val type: CatalogItemType,
    val categoryId: UUID?,
    val sku: String?,
    val barcode: String?,
    val name: String,
    val description: String?,
    val status: CatalogItemStatus,
    val basePrice: Money,
    val costPrice: Money?,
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
