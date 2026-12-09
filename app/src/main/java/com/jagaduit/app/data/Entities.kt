package com.jagaduit.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Arah uang. */
object TransactionType {
    const val OUT = "OUT"
    const val IN = "IN"
}

/** Periode budget. Fase 0 hanya memakai MONTHLY untuk total budget. */
object BudgetPeriod {
    const val DAILY = "DAILY"
    const val WEEKLY = "WEEKLY"
    const val MONTHLY = "MONTHLY"
}

/**
 * Satu transaksi.
 * [amount] disimpan dalam satuan terkecil: rupiah utuh (IDR tidak punya sen).
 * Jangan pakai Double untuk uang.
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val type: String = TransactionType.OUT,
    val categoryId: Long,
    val note: String = "",
    val isImpulse: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String = "",
    val isLockable: Boolean = true
)

/** [categoryId] null berarti budget total semua kategori. */
@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long? = null,
    val period: String = BudgetPeriod.MONTHLY,
    val limitAmount: Long,
    val startDate: Long = System.currentTimeMillis()
)
