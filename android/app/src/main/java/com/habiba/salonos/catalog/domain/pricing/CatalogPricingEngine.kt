package com.habiba.salonos.catalog.domain.pricing

import com.habiba.salonos.catalog.domain.model.CatalogItem
import com.habiba.salonos.shared.domain.money.Money

class CatalogPricingEngine {
    fun baseSellPrice(item: CatalogItem): Money = item.basePrice

    fun taxAmount(item: CatalogItem): Money {
        return if (item.taxable) item.basePrice.percentage(item.taxRateBasisPoints) else Money.zero(item.basePrice.currency)
    }

    fun commissionEstimate(item: CatalogItem): Money {
        val rate = item.commissionRateBasisPoints ?: 0
        return if (item.commissionEligible) item.basePrice.percentage(rate) else Money.zero(item.basePrice.currency)
    }
}
