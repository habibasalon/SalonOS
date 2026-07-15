package com.habiba.salonos.catalog.domain.validation

import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.domain.model.StockMovement
import com.habiba.salonos.catalog.domain.model.StockMovementType

class CatalogValidator {
    fun validateItem(
        item: CatalogItem,
        skuExists: Boolean = false,
        barcodeExists: Boolean = false
    ): CatalogValidationResult {
        val errors = buildList {
            if (item.name.isBlank()) add("name is required")
            if (item.basePrice.isNegative()) add("price must not be negative")
            if (item.costPrice?.isNegative() == true) add("cost must not be negative")
            if ((item.durationMinutes ?: 0) < 0) add("service duration must not be negative")
            if (item.type == CatalogItemType.SERVICE && (item.durationMinutes == null || item.durationMinutes <= 0)) {
                add("service duration is required")
            }
            if (item.taxable && item.taxRateBasisPoints !in 0..10_000) add("tax rate must be between 0 and 10000 basis points")
            if (item.commissionRateBasisPoints != null && item.commissionRateBasisPoints !in 0..10_000) {
                add("commission rate must be between 0 and 10000 basis points")
            }
            if (skuExists) add("SKU already exists")
            if (barcodeExists) add("barcode already exists")
            if (item.trackInventory && item.unit.isNullOrBlank()) add("inventory item unit is required")
            if ((item.lowStockThreshold ?: 0) < 0) add("low stock threshold must not be negative")
            if (item.type != CatalogItemType.PRODUCT && item.trackInventory) {
                add("only product items can track inventory in this phase")
            }
        }
        return CatalogValidationResult(errors)
    }

    fun validateStockMovement(
        movement: StockMovement,
        currentStock: Int,
        allowNegativeStock: Boolean
    ): CatalogValidationResult {
        val errors = buildList {
            if (movement.quantity == 0) add("stock movement quantity must not be zero")
            val nextStock = currentStock + signedQuantity(movement)
            if (!allowNegativeStock && nextStock < 0) add("stock movement would create negative stock")
        }
        return CatalogValidationResult(errors)
    }

    fun signedQuantity(movement: StockMovement): Int {
        val absolute = kotlin.math.abs(movement.quantity)
        return when (movement.movementType) {
            StockMovementType.INITIAL_STOCK,
            StockMovementType.PURCHASE,
            StockMovementType.ADJUSTMENT_IN,
            StockMovementType.RETURN -> absolute
            StockMovementType.SALE,
            StockMovementType.SERVICE_CONSUMPTION,
            StockMovementType.ADJUSTMENT_OUT,
            StockMovementType.WASTAGE -> -absolute
        }
    }
}

data class CatalogValidationResult(val errors: List<String>) {
    val isValid: Boolean = errors.isEmpty()

    fun throwIfInvalid() {
        require(isValid) { errors.joinToString("; ") }
    }
}
