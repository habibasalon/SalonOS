package com.habiba.salonos.analytics.domain

import com.habiba.salonos.analytics.domain.filter.ReportDateRange
import com.habiba.salonos.analytics.domain.filter.ReportDateRangePreset
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class ReportDateRangeTest {
    private val clock = Clock.fixed(Instant.parse("2026-07-12T08:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `calculates today`() {
        val range = ReportDateRange.today(clock)
        assertEquals(ReportDateRangePreset.TODAY, range.preset)
        assertEquals(LocalDate.parse("2026-07-12"), range.startDate)
        assertEquals(LocalDate.parse("2026-07-12"), range.endDateInclusive)
    }

    @Test
    fun `calculates this week from monday to sunday`() {
        val range = ReportDateRange.thisWeek(clock)
        assertEquals(LocalDate.parse("2026-07-06"), range.startDate)
        assertEquals(LocalDate.parse("2026-07-12"), range.endDateInclusive)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `custom range rejects reversed dates`() {
        ReportDateRange.custom(LocalDate.parse("2026-07-12"), LocalDate.parse("2026-07-11"))
    }
}
