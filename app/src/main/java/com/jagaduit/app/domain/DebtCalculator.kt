package com.jagaduit.app.domain

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class DebtPlan(
    /** Sisa hutang saat ini. */
    val remaining: Long,
    /** Bulan yang masih tersedia, termasuk bulan ini. */
    val monthsLeft: Int,
    /** Angsuran wajib per bulan supaya lunas tepat waktu. */
    val monthlyRequired: Long,
    /** Target lunas sudah lewat. */
    val isOverdue: Boolean
)

object DebtCalculator {

    /**
     * Hitung bulan tersisa dari [now] sampai bulan [finishBy].
     * Bulan yang sama dengan [finishBy] bernilai 1.
     */
    fun monthsLeft(finishBy: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): Int {
        val nowMonth = YearMonth.from(Instant.ofEpochMilli(now).atZone(zone))
        val finishMonth = YearMonth.from(Instant.ofEpochMilli(finishBy).atZone(zone))
        val months = ChronoUnit.MONTHS.between(nowMonth, finishMonth).toInt() + 1
        return months.coerceAtLeast(1)
    }

    fun plan(
        remaining: Long,
        finishBy: Long,
        now: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): DebtPlan {
        val months = monthsLeft(finishBy, now, zone)
        val safeRemaining = remaining.coerceAtLeast(0L)
        val required = ceilDiv(safeRemaining, months)
        val noMonthsLeft = monthsLeft(finishBy, now, zone) <= 1 &&
            finishBy < startOfCurrentMonth(now, zone)
        return DebtPlan(
            remaining = safeRemaining,
            monthsLeft = months,
            monthlyRequired = required,
            isOverdue = noMonthsLeft
        )
    }

    /** Pembagian ke atas: 500.000 / 2 = 250.000; 500.001 / 2 = 250.001. */
    fun ceilDiv(amount: Long, divisor: Int): Long {
        val d = divisor.coerceAtLeast(1)
        if (amount <= 0L) return 0L
        return (amount + d - 1) / d
    }

    private fun startOfCurrentMonth(now: Long, zone: ZoneId): Long {
        val month = YearMonth.from(Instant.ofEpochMilli(now).atZone(zone))
        return month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    }
}
