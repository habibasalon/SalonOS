package com.habiba.salonos.shared.domain.money

import java.text.NumberFormat
import java.util.Locale

object MoneyFormatter {
    fun format(money: Money, locale: Locale = Locale.getDefault()): String {
        val format = NumberFormat.getCurrencyInstance(locale).apply {
            currency = java.util.Currency.getInstance(money.currency.code)
            minimumFractionDigits = money.currency.decimalPlaces
            maximumFractionDigits = money.currency.decimalPlaces
        }
        return format.format(money.amount)
    }

    // A simpler formatter if we just want symbol and amount without locale specific grouping
    fun formatSimple(money: Money): String {
        val amountStr = money.amount.setScale(money.currency.decimalPlaces, java.math.RoundingMode.HALF_UP).toPlainString()
        return "${money.currency.symbol}$amountStr"
    }
}
