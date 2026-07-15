package com.habiba.salonos.customers.domain

enum class CustomerSortField {
    Name,
    LastVisit,
    LifetimeSpend,
    VisitCount,
    CreatedAt
}

enum class SortDirection {
    Ascending,
    Descending
}

data class CustomerSort(
    val field: CustomerSortField = CustomerSortField.Name,
    val direction: SortDirection = SortDirection.Ascending
)
