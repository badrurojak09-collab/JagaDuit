package com.jagaduit.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions WHERE createdAt >= :from AND createdAt < :to ORDER BY createdAt DESC")
    fun observeInRange(from: Long, to: Long): Flow<List<TransactionEntity>>

    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE type = 'OUT' AND createdAt >= :from AND createdAt < :to"
    )
    fun observeSpentInRange(from: Long, to: Long): Flow<Long>

    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Delete
    suspend fun delete(transaction: TransactionEntity)
}

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)
}

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets WHERE period = :period ORDER BY startDate DESC LIMIT 1")
    fun observeByPeriod(period: String): Flow<BudgetEntity?>

    @Query("DELETE FROM budgets WHERE categoryId IS NULL AND period = :period")
    suspend fun deleteTotal(period: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity)

    /** Satu budget total per periode: hapus yang lama, lalu simpan yang baru. */
    @Transaction
    suspend fun replaceTotal(period: String, limitAmount: Long, startDate: Long) {
        deleteTotal(period)
        insert(
            BudgetEntity(
                categoryId = null,
                period = period,
                limitAmount = limitAmount,
                startDate = startDate
            )
        )
    }
}
