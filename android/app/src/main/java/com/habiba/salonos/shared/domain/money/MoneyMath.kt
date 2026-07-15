package com.habiba.salonos.shared.domain.money

object MoneyMath {
    fun sum(values: Iterable<Money>, currency: CurrencyCode): Money {
        return values.fold(Money.zero(currency)) { total, value -> total + value }
    }

    fun percentage(amount: Money, basisPoints: Int): Money {
        return amount.percentage(basisPoints)
    }
}
