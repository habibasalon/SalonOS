package com.habiba.salonos.catalog.domain

import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.domain.model.StockMovement
import com.habiba.salonos.catalog.domain.model.StockMovementType
import com.habiba.salonos.catalog.domain.validation.CatalogValidator
import com.habiba.salonos.catalog.data.mapper.toEntity
import com.habiba.salonos.catalog.sync.CatalogSyncPayloads
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import com.habiba.salonos.sync.domain.SyncOperation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class CatalogValidatorTest {
    private val validator = CatalogValidator()

    @Test
    fun `name is required`() {
        val result = validator.validateItem(item(name = ""))
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("name") })
    }

    @Test
    fun `service requires valid duration`() {
        val result = validator.validateItem(item(type = CatalogItemType.SERVICE, durationMinutes = null))
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("duration") })
    }

    @Test
    fun `product inventory requires unit when tracked`() {
        val result = validator.validateItem(item(type = CatalogItemType.PRODUCT, trackInventory = true, unit = null))
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("unit") })
    }

    @Test
    fun `money values must not be negative`() {
        val result = validator.validateItem(item(basePrice = Money.local(-1)))
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("price") })
    }

    @Test
    fun `stock movement quantity must not be zero`() {
        val result = validator.validateStockMovement(movement(quantity = 0), currentStock = 10, allowNegativeStock = false)
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("zero") })
    }

    @Test
    fun `prevents negative stock by default`() {
        val result = validator.validateStockMovement(
            movement(type = StockMovementType.SALE, quantity = 5),
            currentStock = 2,
            allowNegativeStock = false
        )
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("negative") })
    }

    @Test
    fun `allows negative stock when explicitly allowed`() {
        val result = validator.validateStockMovement(
            movement(type = StockMovementType.SALE, quantity = 5),
            currentStock = 2,
            allowNegativeStock = true
        )
        assertTrue(result.isValid)
    }

    @Test
    fun `duplicate SKU and barcode are rejected`() {
        val result = validator.validateItem(item(), skuExists = true, barcodeExists = true)
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.contains("SKU") })
        assertTrue(result.errors.any { it.contains("barcode") })
    }

    @Test
    fun `catalog sync payload contains envelope entityId`() {
        val item = item()
        val payload = CatalogSyncPayloads.item(item.toEntity(), SyncOperation.CREATE)
        val parsed = Json.parseToJsonElement(payload) as JsonObject

        assertEquals(item.id.toString(), parsed.stringValue("entityId"))
        assertEquals("CATALOG_ITEM", parsed.stringValue("entityType"))
        assertEquals("UPSERT", parsed.stringValue("operation"))
        assertEquals("Haircut", (parsed["data"] as JsonObject).stringValue("name"))
    }

    private fun item(
        name: String = "Haircut",
        type: CatalogItemType = CatalogItemType.SERVICE,
        basePrice: Money = Money.local(1_500),
        durationMinutes: Int? = 30,
        trackInventory: Boolean = false,
        unit: String? = "piece"
    ): CatalogItem {
        val now = LocalDateTime.now()
        return CatalogItem(
            id = UUID.randomUUID(),
            organizationId = "org",
            branchId = UUID.randomUUID(),
            type = type,
            categoryId = null,
            sku = "SKU-1",
            barcode = "BAR-1",
            name = name,
            description = null,
            status = CatalogItemStatus.ACTIVE,
            basePrice = basePrice,
            costPrice = null,
            taxable = true,
            taxRateBasisPoints = 1_700,
            durationMinutes = durationMinutes,
            requiresAppointment = type == CatalogItemType.SERVICE,
            requiresStaff = type == CatalogItemType.SERVICE,
            trackInventory = trackInventory,
            stockQuantity = 0,
            lowStockThreshold = 2,
            unit = unit,
            brand = null,
            supplierName = null,
            commissionEligible = true,
            commissionRateBasisPoints = 1_000,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            createdBy = null,
            updatedBy = null,
            syncState = SyncStatus.PENDING,
            version = 1L
        )
    }

    private fun movement(
        type: StockMovementType = StockMovementType.PURCHASE,
        quantity: Int = 1
    ): StockMovement = StockMovement(
        id = UUID.randomUUID(),
        organizationId = "org",
        branchId = UUID.randomUUID(),
        catalogItemId = UUID.randomUUID(),
        movementType = type,
        quantity = quantity,
        unitCost = null,
        reason = null,
        referenceType = null,
        referenceId = null,
        createdAt = LocalDateTime.now(),
        createdBy = null,
        syncState = SyncStatus.PENDING,
        version = 1L
    )
}

private fun JsonObject.stringValue(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
