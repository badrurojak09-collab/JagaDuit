package com.jagaduit.app.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Rentang waktu: awal ikut, akhir tidak ikut. */
data class TimeRange(val startInclusive: Long, val endExclusive: Long)

object Period {

    data class MonthRange(val yearMonth: YearMonth, val range: TimeRange)

    fun dayRange(millis: Long, zone: ZoneId = ZoneId.systemDefault()): TimeRange {
        val date = toDate(millis, zone)
        return TimeRange(
            startInclusive = startOfDay(date, zone),
            endExclusive = startOfDay(date.plusDays(1), zone)
        )
    }

    fun monthRange(millis: Long, zone: ZoneId = ZoneId.systemDefault()): TimeRange {
        val firstDay = toDate(millis, zone).withDayOfMonth(1)
        return TimeRange(
            startInclusive = startOfDay(firstDay, zone),
            endExclusive = startOfDay(firstDay.plusMonths(1), zone)
        )
    }

    fun month(millis: Long, zone: ZoneId = ZoneId.systemDefault()): MonthRange {
        val date = toDate(millis, zone)
        return MonthRange(
            yearMonth = YearMonth.from(date),
            range = monthRange(millis, zone)
        )
    }

    /** Awal bulan dari [monthsAhead] bulan ke depan. 0 berarti bulan ini. */
    fun startOfMonthAhead(
        monthsAhead: Int,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): Long {
        val firstOfMonth = toDate(now, zone).withDayOfMonth(1)
        return startOfDay(firstOfMonth.plusMonths(monthsAhead.coerceAtLeast(0).toLong()), zone)
    }

    /** Hari tersisa sampai akhir bulan, termasuk hari ini. */
    fun daysLeftInMonth(millis: Long, zone: ZoneId = ZoneId.systemDefault()): Int {
        val date = toDate(millis, zone)
        return date.lengthOfMonth() - date.dayOfMonth + 1
    }

    private fun toDate(millis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    private fun startOfDay(date: LocalDate, zone: ZoneId): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()
}
