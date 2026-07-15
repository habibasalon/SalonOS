package com.habiba.salonos.catalog.data.mapper

import com.habiba.salonos.catalog.data.local.entity.CatalogCategoryEntity
import com.habiba.salonos.catalog.data.local.entity.CatalogItemEntity
import com.habiba.salonos.catalog.data.local.entity.StockMovementEntity
import com.habiba.salonos.catalog.domain.model.CatalogCategory
import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.StockMovement
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money

fun CatalogItemEntity.toDomain(): CatalogItem = CatalogItem(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    type = type,
    categoryId = categoryId,
    sku = sku,
    barcode = barcode,
    name = name,
    description = description,
    status = status,
    basePrice = Money.fromMinor(basePriceMinor, CurrencyCode.valueOf(basePriceCurrency)),
    costPrice = costPriceMinor?.let { Money.fromMinor(it, CurrencyCode.valueOf(requireNotNull(costPriceCurrency))) },
    taxable = taxable,
    taxRateBasisPoints = taxRateBasisPoints,
    durationMinutes = durationMinutes,
    requiresAppointment = requiresAppointment,
    requiresStaff = requiresStaff,
    trackInventory = trackInventory,
    stockQuantity = stockQuantity,
    lowStockThreshold = lowStockThreshold,
    unit = unit,
    brand = brand,
    supplierName = supplierName,
    commissionEligible = commissionEligible,
    commissionRateBasisPoints = commissionRateBasisPoints,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    createdBy = createdBy,
    updatedBy = updatedBy,
    syncState = syncState,
    version = version
)

fun CatalogItem.toEntity(): CatalogItemEntity = CatalogItemEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    type = type,
    categoryId = categoryId,
    sku = sku,
    barcode = barcode,
    name = name,
    description = description,
    status = status,
    basePriceMinor = basePrice.amountMinor,
    basePriceCurrency = basePrice.currency.name,
    costPriceMinor = costPrice?.amountMinor,
    costPriceCurrency = costPrice?.currency?.name,
    taxable = taxable,
    taxRateBasisPoints = taxRateBasisPoints,
    durationMinutes = durationMinutes,
    requiresAppointment = requiresAppointment,
    requiresStaff = requiresStaff,
    trackInventory = trackInventory,
    stockQuantity = stockQuantity,
    lowStockThreshold = lowStockThreshold,
    unit = unit,
    brand = brand,
    supplierName = supplierName,
    commissionEligible = commissionEligible,
    commissionRateBasisPoints = commissionRateBasisPoints,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    createdBy = createdBy,
    updatedBy = updatedBy,
    syncState = syncState,
    version = version
)

fun CatalogCategoryEntity.toDomain(): CatalogCategory = CatalogCategory(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    name = name,
    description = description,
    type = type,
    sortOrder = sortOrder,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncState = syncState,
    version = version
)

fun CatalogCategory.toEntity(): CatalogCategoryEntity = CatalogCategoryEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    name = name,
    description = description,
    type = type,
    sortOrder = sortOrder,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    syncState = syncState,
    version = version
)

fun StockMovementEntity.toDomain(): StockMovement = StockMovement(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    catalogItemId = catalogItemId,
    movementType = movementType,
    quantity = quantity,
    unitCost = unitCostMinor?.let { Money.fromMinor(it, CurrencyCode.valueOf(requireNotNull(unitCostCurrency))) },
    reason = reason,
    referenceType = referenceType,
    referenceId = referenceId,
    createdAt = createdAt,
    createdBy = createdBy,
    syncState = syncState,
    version = version
)

fun StockMovement.toEntity(): StockMovementEntity = StockMovementEntity(
    id = id,
    organizationId = organizationId,
    branchId = branchId,
    catalogItemId = catalogItemId,
    movementType = movementType,
    quantity = quantity,
    unitCostMinor = unitCost?.amountMinor,
    unitCostCurrency = unitCost?.currency?.name,
    reason = reason,
    referenceType = referenceType,
    referenceId = referenceId,
    createdAt = createdAt,
    createdBy = createdBy,
    syncState = syncState,
    version = version
)
