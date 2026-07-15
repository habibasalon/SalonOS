package com.habiba.salonos.customers.domain

import com.habiba.salonos.shared.domain.money.Money
import java.time.LocalDateTime

data class CustomerStatistics(
    val visitCount: Int,
    val averageSpend: Money,
    val lifetimeSpend: Money,
    val lastVisit: LocalDateTime?,
    val pendingBalance: Money,
    val loyaltyPoints: Int
)
