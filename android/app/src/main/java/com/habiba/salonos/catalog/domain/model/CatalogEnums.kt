package com.habiba.salonos.catalog.domain.model

enum class CatalogItemType {
    SERVICE,
    PRODUCT,
    PACKAGE,
    GIFT_CARD
}

enum class CatalogItemStatus {
    ACTIVE,
    INACTIVE,
    ARCHIVED
}

enum class StockMovementType {
    INITIAL_STOCK,
    PURCHASE,
    SALE,
    SERVICE_CONSUMPTION,
    ADJUSTMENT_IN,
    ADJUSTMENT_OUT,
    RETURN,
    WASTAGE
}
