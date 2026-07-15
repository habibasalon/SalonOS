package com.habiba.salonos.catalog.domain

import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.catalog.domain.model.CatalogItemStatus
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.domain.pricing.CatalogPricingEngine
import com.habiba.salonos.shared.domain.money.Money
import com.habiba.salonos.sync.SyncStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class CatalogPricingEngineTest {
    private val engine = CatalogPricingEngine()

    @Test
    fun `returns base sell price`() {
        val item = item(basePrice = Money.local(2_000))
        assertEquals(Money.local(2_000), engine.baseSellPrice(item))
    }

    @Test
    fun `calculates tax using basis points`() {
        val item = item(basePrice = Money.local(10_000), taxable = true, taxRateBasisPoints = 1_700)
        assertEquals(Money.local(1_700), engine.taxAmount(item))
    }

    @Test
    fun `calculates commission using basis points`() {
        val item = item(basePrice = Money.local(10_000), commissionEligible = true, commissionRateBasisPoints = 1_500)
        assertEquals(Money.local(1_500), engine.commissionEstimate(item))
    }

    @Test
    fun `returns zero tax and commission when disabled`() {
        val item = item(taxable = false, commissionEligible = false)
        assertEquals(Money.local(0), engine.taxAmount(item))
        assertEquals(Money.local(0), engine.commissionEstimate(item))
    }

    private fun item(
        basePrice: Money = Money.local(10_000),
        taxable: Boolean = true,
        taxRateBasisPoints: Int = 1_700,
        commissionEligible: Boolean = true,
        commissionRateBasisPoints: Int? = 1_000
    ): CatalogItem {
        val now = LocalDateTime.now()
        return CatalogItem(
            id = UUID.randomUUID(),
            organizationId = "org",
            branchId = UUID.randomUUID(),
            type = CatalogItemType.SERVICE,
            categoryId = null,
            sku = null,
            barcode = null,
            name = "Facial",
            description = null,
            status = CatalogItemStatus.ACTIVE,
            basePrice = basePrice,
            costPrice = null,
            taxable = taxable,
            taxRateBasisPoints = taxRateBasisPoints,
            durationMinutes = 45,
            requiresAppointment = true,
            requiresStaff = true,
            trackInventory = false,
            stockQuantity = 0,
            lowStockThreshold = null,
            unit = null,
            brand = null,
            supplierName = null,
            commissionEligible = commissionEligible,
            commissionRateBasisPoints = commissionRateBasisPoints,
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            createdBy = null,
            updatedBy = null,
            syncState = SyncStatus.PENDING,
            version = 1L
        )
    }
}
