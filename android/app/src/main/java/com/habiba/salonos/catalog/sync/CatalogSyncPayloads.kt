package com.habiba.salonos.catalog.sync

import com.habiba.salonos.catalog.data.local.entity.CatalogCategoryEntity
import com.habiba.salonos.catalog.data.local.entity.CatalogItemEntity
import com.habiba.salonos.catalog.data.local.entity.StockMovementEntity
import com.habiba.salonos.sync.serializer.CanonicalSyncPayload
import com.habiba.salonos.sync.serializer.putNullable
import com.habiba.salonos.sync.serializer.putNullableInt
import com.habiba.salonos.sync.serializer.putNullableLong
import com.habiba.salonos.sync.domain.SyncEntityType
import com.habiba.salonos.sync.domain.SyncOperation
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object CatalogSyncPayloads {
    fun item(item: CatalogItemEntity, operation: SyncOperation): String = CanonicalSyncPayload.encode(
        entityId = item.id.toString(),
        entityType = SyncEntityType.CATALOG_ITEM,
        operation = operation,
        updatedAt = item.updatedAt.toString(),
        deletedAt = item.deletedAt?.toString(),
        branchId = item.branchId.toString(),
        organizationId = item.organizationId,
        entityVersion = item.version,
        data = buildJsonObject {
            put("type", item.type.name)
            putNullable("categoryId", item.categoryId?.toString())
            putNullable("sku", item.sku)
            putNullable("barcode", item.barcode)
            put("name", item.name)
            putNullable("description", item.description)
            put("status", item.status.name)
            put("basePriceMinor", item.basePriceMinor)
            put("basePriceCurrency", item.basePriceCurrency)
            putNullableLong("costPriceMinor", item.costPriceMinor)
            putNullable("costPriceCurrency", item.costPriceCurrency)
            put("taxable", item.taxable)
            put("taxRateBasisPoints", item.taxRateBasisPoints)
            putNullableInt("durationMinutes", item.durationMinutes)
            put("requiresAppointment", item.requiresAppointment)
            put("requiresStaff", item.requiresStaff)
            put("trackInventory", item.trackInventory)
            put("stockQuantity", item.stockQuantity)
            putNullableInt("lowStockThreshold", item.lowStockThreshold)
            putNullable("unit", item.unit)
            putNullable("brand", item.brand)
            putNullable("supplierName", item.supplierName)
            put("commissionEligible", item.commissionEligible)
            putNullableInt("commissionRateBasisPoints", item.commissionRateBasisPoints)
            put("createdAt", item.createdAt.toString())
        }
    )

    fun category(category: CatalogCategoryEntity, operation: SyncOperation): String = CanonicalSyncPayload.encode(
        entityId = category.id.toString(),
        entityType = SyncEntityType.CATALOG_CATEGORY,
        operation = operation,
        updatedAt = category.updatedAt.toString(),
        deletedAt = category.deletedAt?.toString(),
        branchId = category.branchId.toString(),
        organizationId = category.organizationId,
        entityVersion = category.version,
        data = buildJsonObject {
            put("name", category.name)
            putNullable("description", category.description)
            putNullable("type", category.type?.name)
            put("sortOrder", category.sortOrder)
            put("status", category.status.name)
            put("createdAt", category.createdAt.toString())
        }
    )

    fun stockMovement(movement: StockMovementEntity): String = CanonicalSyncPayload.encode(
        entityId = movement.id.toString(),
        entityType = SyncEntityType.STOCK_MOVEMENT,
        operation = SyncOperation.CREATE,
        updatedAt = movement.createdAt.toString(),
        branchId = movement.branchId.toString(),
        organizationId = movement.organizationId,
        entityVersion = movement.version,
        data = buildJsonObject {
            put("catalogItemId", movement.catalogItemId.toString())
            put("movementType", movement.movementType.name)
            put("quantity", movement.quantity)
            putNullableLong("unitCostMinor", movement.unitCostMinor)
            putNullable("unitCostCurrency", movement.unitCostCurrency)
            putNullable("reason", movement.reason)
            putNullable("referenceType", movement.referenceType)
            putNullable("referenceId", movement.referenceId)
            put("createdAt", movement.createdAt.toString())
        }
    )
}
