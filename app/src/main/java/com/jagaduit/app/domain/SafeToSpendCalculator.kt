package com.jagaduit.app.domain

data class SafeToSpendInput(
    /** Uang yang tersedia periode ini: uang masuk bulan ini, atau budget jika kosong. */
    val funds: Long,
    /** Uang yang sudah keluar di periode berjalan. */
    val spent: Long,
    /** Tagihan wajib yang belum dibayar di periode berjalan. */
    val fixedBillsLeft: Long,
    /** Total angsuran hutang yang wajib dibayar bulan ini. */
    val debtDueThisMonth: Long,
    /** Hari tersisa di periode berjalan. */
    val daysLeft: Int
)

data class SafeToSpendResult(
    /** Angka aman yang boleh dipakai hari ini. */
    val perDay: Long,
    /** Sisa uang setelah pengeluaran, tidak pernah negatif. */
    val remaining: Long,
    /** Sisa uang setelah pengeluaran dan komitmen. */
    val usable: Long,
    /** Pengeluaran sudah melewati uang yang tersedia. */
    val isOverBudget: Boolean
)

object SafeToSpendCalculator {

    fun calculate(input: SafeToSpendInput): SafeToSpendResult {
        val remaining = (input.funds - input.spent).coerceAtLeast(0L)
        val commitments = input.fixedBillsLeft + input.debtDueThisMonth
        val usable = (remaining - commitments).coerceAtLeast(0L)
        val days = input.daysLeft.coerceAtLeast(1)
        return SafeToSpendResult(
            perDay = usable / days,
            remaining = remaining,
            usable = usable,
            isOverBudget = input.spent > input.funds
        )
    }
}
