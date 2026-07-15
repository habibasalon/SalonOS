package com.habiba.salonos.analytics.domain.filter

import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

enum class ReportDateRangePreset {
    TODAY,
    YESTERDAY,
    THIS_WEEK,
    LAST_WEEK,
    THIS_MONTH,
    LAST_MONTH,
    CUSTOM
}

data class ReportDateRange(
    val preset: ReportDateRangePreset,
    val startDate: LocalDate,
    val endDateInclusive: LocalDate
) {
    init {
        require(!endDateInclusive.isBefore(startDate)) { "Report end date must not be before start date" }
    }

    val startDateTime: LocalDateTime = startDate.atStartOfDay()
    val endDateTimeExclusive: LocalDateTime = endDateInclusive.plusDays(1).atStartOfDay()

    fun startIsoDateTime(): String = startDateTime.toString()
    fun endIsoDateTimeExclusive(): String = endDateTimeExclusive.toString()
    fun startIsoDate(): String = startDate.toString()
    fun endIsoDateExclusive(): String = endDateInclusive.plusDays(1).toString()

    fun startEpochMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return startDateTime.atZone(zoneId).toInstant().toEpochMilli()
    }

    fun endEpochMillisExclusive(zoneId: ZoneId = ZoneId.systemDefault()): Long {
        return LocalDateTime.of(endDateInclusive.plusDays(1), LocalTime.MIDNIGHT).atZone(zoneId).toInstant().toEpochMilli()
    }

    companion object {
        fun today(clock: Clock = Clock.systemDefaultZone()): ReportDateRange {
            val today = LocalDate.now(clock)
            return ReportDateRange(ReportDateRangePreset.TODAY, today, today)
        }

        fun yesterday(clock: Clock = Clock.systemDefaultZone()): ReportDateRange {
            val yesterday = LocalDate.now(clock).minusDays(1)
            return ReportDateRange(ReportDateRangePreset.YESTERDAY, yesterday, yesterday)
        }

        fun thisWeek(clock: Clock = Clock.systemDefaultZone()): ReportDateRange {
            val today = LocalDate.now(clock)
            val start = today.minusDays((today.dayOfWeek.value - 1).toLong())
            return ReportDateRange(ReportDateRangePreset.THIS_WEEK, start, start.plusDays(6))
        }

        fun lastWeek(clock: Clock = Clock.systemDefaultZone()): ReportDateRange {
            val thisWeekStart = thisWeek(clock).startDate
            val lastWeekStart = thisWeekStart.minusWeeks(1)
            return ReportDateRange(ReportDateRangePreset.LAST_WEEK, lastWeekStart, lastWeekStart.plusDays(6))
        }

        fun thisMonth(clock: Clock = Clock.systemDefaultZone()): ReportDateRange {
            val today = LocalDate.now(clock)
            val start = today.withDayOfMonth(1)
            return ReportDateRange(ReportDateRangePreset.THIS_MONTH, start, start.plusMonths(1).minusDays(1))
        }

        fun lastMonth(clock: Clock = Clock.systemDefaultZone()): ReportDateRange {
            val thisMonthStart = thisMonth(clock).startDate
            val lastMonthStart = thisMonthStart.minusMonths(1)
            return ReportDateRange(ReportDateRangePreset.LAST_MONTH, lastMonthStart, thisMonthStart.minusDays(1))
        }

        fun custom(startDate: LocalDate, endDateInclusive: LocalDate): ReportDateRange {
            return ReportDateRange(ReportDateRangePreset.CUSTOM, startDate, endDateInclusive)
        }
    }
}
