package com.jagaduit.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeToSpendCalculatorTest {

    @Test
    fun `full budget split over remaining days`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(budgetLimit = 600_000, spent = 0, fixedBillsLeft = 0, daysLeft = 15)
        )
        assertEquals(40_000, result.perDay)
        assertEquals(600_000, result.remaining)
        assertFalse(result.isOverBudget)
    }

    @Test
    fun `fixed bills are subtracted before division`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                budgetLimit = 600_000,
                spent = 150_000,
                fixedBillsLeft = 150_000,
                daysLeft = 15
            )
        )
        assertEquals(20_000, result.perDay)
        assertEquals(450_000, result.remaining)
    }

    @Test
    fun `over budget gives zero and flag`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(budgetLimit = 100_000, spent = 150_000, fixedBillsLeft = 0, daysLeft = 10)
        )
        assertEquals(0, result.perDay)
        assertEquals(0, result.remaining)
        assertTrue(result.isOverBudget)
    }

    @Test
    fun `zero or negative days count as one day`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(budgetLimit = 300_000, spent = 0, fixedBillsLeft = 0, daysLeft = 0)
        )
        assertEquals(300_000, result.perDay)
    }

    @Test
    fun `no budget gives zero safe amount`() {
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(budgetLimit = 0, spent = 0, fixedBillsLeft = 0, daysLeft = 10)
        )
        assertEquals(0, result.perDay)
        assertFalse(result.isOverBudget)
    }
}
