package com.habiba.salonos.shared.domain.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTest {
    @Test
    fun `adds and subtracts matching currencies`() {
        assertEquals(Money.local(150), Money.local(100) + Money.local(50))
        assertEquals(Money.local(50), Money.local(100) - Money.local(50))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects currency mismatch`() {
        Money.local(100) + Money.fromMinor(100, CurrencyCode.USD)
    }

    @Test
    fun `detects zero and negative values`() {
        assertTrue(Money.local(0).isZero())
        assertTrue(Money.local(-1).isNegative())
    }

    @Test
    fun `multiplies by quantity`() {
        assertEquals(Money.local(300), Money.local(100) * 3)
    }

    @Test
    fun `calculates percentage with half-up rounding`() {
        assertEquals(Money.local(13), Money.local(125).percentage(1000))
    }

    @Test
    fun `handles large values`() {
        assertEquals(Money.local(9_000_000_000), Money.local(3_000_000_000) * 3)
    }

    @Test
    fun `converts decimal storage strings to minor units`() {
        assertEquals(Money.fromMinor(12345, CurrencyCode.USD), Money.fromDecimalString("123.45", CurrencyCode.USD))
    }
}
