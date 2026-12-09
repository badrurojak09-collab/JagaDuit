package com.jagaduit.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DebtCalculatorTest {

    private val zone = ZoneId.of("Asia/Jakarta")
    private val now = LocalDate.of(2026, 12, 9)
        .atStartOfDay(zone).toInstant().toEpochMilli()

    private fun monthStart(year: Int, month: Int): Long =
        LocalDate.of(year, month, 1).atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun `finish this month counts as one month left`() {
        assertEquals(1, DebtCalculator.monthsLeft(monthStart(2026, 12), now, zone))
    }

    @Test
    fun `finish next month counts as two months left`() {
        assertEquals(2, DebtCalculator.monthsLeft(monthStart(2027, 1), now, zone))
    }

    @Test
    fun `monthly installment splits remaining over months`() {
        val plan = DebtCalculator.plan(
            remaining = 1_200_000,
            finishBy = monthStart(2027, 1),
            now = now,
            zone = zone
        )
        assertEquals(2, plan.monthsLeft)
        assertEquals(600_000, plan.monthlyRequired)
        assertFalse(plan.isOverdue)
    }

    @Test
    fun `odd remaining rounds up`() {
        val plan = DebtCalculator.plan(
            remaining = 500_001,
            finishBy = monthStart(2027, 1),
            now = now,
            zone = zone
        )
        assertEquals(250_001, plan.monthlyRequired)
    }

    @Test
    fun `finish date in the past is overdue`() {
        val plan = DebtCalculator.plan(
            remaining = 400_000,
            finishBy = monthStart(2026, 10),
            now = now,
            zone = zone
        )
        assertTrue(plan.isOverdue)
        assertEquals(1, plan.monthsLeft)
        assertEquals(400_000, plan.monthlyRequired)
    }

    @Test
    fun `paid off debt needs no installment`() {
        val plan = DebtCalculator.plan(
            remaining = 0,
            finishBy = monthStart(2027, 1),
            now = now,
            zone = zone
        )
        assertEquals(0, plan.monthlyRequired)
    }
}
