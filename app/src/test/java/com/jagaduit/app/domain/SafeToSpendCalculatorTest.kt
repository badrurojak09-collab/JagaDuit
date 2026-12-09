package com.jagaduit.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeToSpendCalculatorTest {

    @Test
    fun `full funds split over remaining days`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = 600_000,
                spent = 0,
                fixedBillsLeft = 0,
                debtDueThisMonth = 0,
                daysLeft = 15
            )
        )
        assertEquals(40_000, result.perDay)
        assertEquals(600_000, result.remaining)
        assertFalse(result.isOverBudget)
    }

    @Test
    fun `bills and debt are subtracted before division`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = 600_000,
                spent = 150_000,
                fixedBillsLeft = 100_000,
                debtDueThisMonth = 200_000,
                daysLeft = 15
            )
        )
        // 600.000 - 150.000 - 100.000 - 200.000 = 150.000; 150.000 / 15 = 10.000
        assertEquals(10_000, result.perDay)
        assertEquals(450_000, result.remaining)
        assertEquals(150_000, result.usable)
    }

    @Test
    fun `over budget gives zero and flag`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = 100_000,
                spent = 150_000,
                fixedBillsLeft = 0,
                debtDueThisMonth = 0,
                daysLeft = 10
            )
        )
        assertEquals(0, result.perDay)
        assertEquals(0, result.remaining)
        assertTrue(result.isOverBudget)
    }

    @Test
    fun `commitments bigger than remaining money give zero per day`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = 300_000,
                spent = 0,
                fixedBillsLeft = 100_000,
                debtDueThisMonth = 250_000,
                daysLeft = 10
            )
        )
        assertEquals(0, result.perDay)
        assertEquals(0, result.usable)
        assertFalse(result.isOverBudget)
    }

    @Test
    fun `zero days count as one day`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = 300_000,
                spent = 0,
                fixedBillsLeft = 0,
                debtDueThisMonth = 0,
                daysLeft = 0
            )
        )
        assertEquals(300_000, result.perDay)
    }

    @Test
    fun `no funds gives zero safe amount`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = 0,
                spent = 0,
                fixedBillsLeft = 0,
                debtDueThisMonth = 0,
                daysLeft = 10
            )
        )
        assertEquals(0, result.perDay)
        assertFalse(result.isOverBudget)
    }
}
