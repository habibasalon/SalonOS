package com.habiba.salonos.catalog.domain.model

import com.habiba.salonos.invoices.domain.model.InvoiceItemType

fun CatalogItemType.toInvoiceItemTypeOrNull(): InvoiceItemType? = when (this) {
    CatalogItemType.SERVICE -> InvoiceItemType.SERVICE
    CatalogItemType.PRODUCT -> InvoiceItemType.PRODUCT
    CatalogItemType.PACKAGE,
    CatalogItemType.GIFT_CARD -> null
}
