package com.jagaduit.app.domain

data class SafeToSpendInput(
    /** Budget total untuk periode berjalan. */
    val budgetLimit: Long,
    /** Uang yang sudah keluar di periode berjalan. */
    val spent: Long,
    /** Tagihan wajib yang belum dibayar di periode berjalan. */
    val fixedBillsLeft: Long,
    /** Hari tersisa di periode berjalan. */
    val daysLeft: Int
)

data class SafeToSpendResult(
    /** Angka aman yang boleh dipakai hari ini. */
    val perDay: Long,
    /** Sisa budget setelah pengeluaran, tidak pernah negatif. */
    val remaining: Long,
    val isOverBudget: Boolean
)

object SafeToSpendCalculator {

    fun calculate(input: SafeToSpendInput): SafeToSpendResult {
        val remaining = (input.budgetLimit - input.spent).coerceAtLeast(0L)
        val usable = (remaining - input.fixedBillsLeft).coerceAtLeast(0L)
        val days = input.daysLeft.coerceAtLeast(1)
        return SafeToSpendResult(
            perDay = usable / days,
            remaining = remaining,
            isOverBudget = input.spent > input.budgetLimit
        )
    }
}
