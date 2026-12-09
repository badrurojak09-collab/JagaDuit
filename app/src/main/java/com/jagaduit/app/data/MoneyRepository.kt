package com.jagaduit.app.data

import kotlinx.coroutines.flow.Flow

class MoneyRepository(private val db: AppDatabase) {

    private val transactionDao = db.transactionDao()
    private val categoryDao = db.categoryDao()
    private val budgetDao = db.budgetDao()

    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()

    fun observeTransactionsInRange(from: Long, to: Long): Flow<List<TransactionEntity>> =
        transactionDao.observeInRange(from, to)

    fun observeSpentInRange(from: Long, to: Long): Flow<Long> =
        transactionDao.observeSpentInRange(from, to)

    fun observeMonthlyBudget(): Flow<BudgetEntity?> =
        budgetDao.observeByPeriod(BudgetPeriod.MONTHLY)

    suspend fun saveMonthlyBudget(limitAmount: Long) {
        budgetDao.replaceTotal(
            period = BudgetPeriod.MONTHLY,
            limitAmount = limitAmount,
            startDate = System.currentTimeMillis()
        )
    }

    suspend fun addOutgoing(
        amount: Long,
        categoryId: Long,
        note: String,
        isImpulse: Boolean = false
    ) {
        transactionDao.insert(
            TransactionEntity(
                amount = amount,
                type = TransactionType.OUT,
                categoryId = categoryId,
                note = note,
                isImpulse = isImpulse
            )
        )
    }

    suspend fun delete(transaction: TransactionEntity) = transactionDao.delete(transaction)
}
