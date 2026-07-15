package com.habiba.salonos.customers.domain

import java.util.UUID

data class CustomerFilters(
    val query: String? = null,
    val status: CustomerStatus? = null,
    val branchId: UUID? = null,
    val minVisitCount: Int? = null,
    val maxVisitCount: Int? = null,
    val hasPendingBalance: Boolean? = null
)
