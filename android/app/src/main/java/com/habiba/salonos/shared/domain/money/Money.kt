package com.habiba.salonos.shared.domain.money

import java.math.BigDecimal
import java.math.RoundingMode

data class Money(
    val amountMinor: Long,
    val currency: CurrencyCode
) : Comparable<Money> {
    val amount: BigDecimal
        get() = BigDecimal.valueOf(amountMinor, currency.decimalPlaces)

    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        return copy(amountMinor = Math.addExact(amountMinor, other.amountMinor))
    }

    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        return copy(amountMinor = Math.subtractExact(amountMinor, other.amountMinor))
    }

    operator fun times(quantity: Int): Money {
        return copy(amountMinor = Math.multiplyExact(amountMinor, quantity.toLong()))
    }

    fun multiply(quantity: Long): Money {
        return copy(amountMinor = Math.multiplyExact(amountMinor, quantity))
    }

    fun percentage(basisPoints: Int): Money {
        val calculated = BigDecimal(amountMinor)
            .multiply(BigDecimal(basisPoints))
            .divide(BigDecimal(10_000), 0, RoundingMode.HALF_UP)
        return copy(amountMinor = calculated.longValueExact())
    }

    override fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return amountMinor.compareTo(other.amountMinor)
    }

    fun isZero(): Boolean = amountMinor == 0L
    fun isPositive(): Boolean = amountMinor > 0L
    fun isNegative(): Boolean = amountMinor < 0L

    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) {
            "Currency mismatch: ${currency.code} and ${other.currency.code}"
        }
    }

    companion object {
        val BUSINESS_CURRENCY: CurrencyCode = CurrencyCode.PKR

        fun zero(currency: CurrencyCode): Money = Money(0L, currency)

        fun fromMinor(amountMinor: Long, currency: CurrencyCode): Money {
            return Money(amountMinor, currency)
        }

        fun fromDecimalString(value: String, currency: CurrencyCode): Money {
            val scaled = BigDecimal(value).setScale(currency.decimalPlaces, RoundingMode.HALF_UP)
            return Money(scaled.movePointRight(currency.decimalPlaces).longValueExact(), currency)
        }

        fun local(amountMinor: Long): Money = Money(amountMinor, BUSINESS_CURRENCY)
    }
}
