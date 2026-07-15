package com.habiba.salonos.shared.domain.money

enum class CurrencyCode(val code: String, val symbol: String, val decimalPlaces: Int) {
    PKR("PKR", "Rs", 0),
    USD("USD", "$", 2),
    EUR("EUR", "EUR", 2),
    GBP("GBP", "GBP", 2),
    INR("INR", "INR", 2)
}
