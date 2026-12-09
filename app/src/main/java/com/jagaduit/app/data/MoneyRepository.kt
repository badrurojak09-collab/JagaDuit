package com.jagaduit.app.data

import com.jagaduit.app.domain.Period
import kotlinx.coroutines.flow.Flow

class MoneyRepository(private val db: AppDatabase) {

    private val transactionDao = db.transactionDao()
    private val categoryDao = db.categoryDao()
    private val budgetDao = db.budgetDao()
    private val incomeDao = db.incomeDao()
    private val debtDao = db.debtDao()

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

    // Uang masuk

    fun observeIncomeTotalInRange(from: Long, to: Long): Flow<Long> =
        incomeDao.observeTotalInRange(from, to)

    fun observeIncomeInRange(from: Long, to: Long): Flow<List<IncomeEntity>> =
        incomeDao.observeInRange(from, to)

    suspend fun addIncome(amount: Long, source: String) {
        incomeDao.insert(IncomeEntity(amount = amount, source = source))
    }

    suspend fun deleteIncome(income: IncomeEntity) = incomeDao.delete(income)

    // Hutang

    fun observeDebts(): Flow<List<DebtEntity>> = debtDao.observeAll()

    suspend fun addDebt(name: String, remainingAmount: Long, finishBy: Long) {
        debtDao.insert(
            DebtEntity(
                name = name,
                remainingAmount = remainingAmount,
                finishBy = finishBy
            )
        )
    }

    suspend fun payDebt(debt: DebtEntity, amount: Long) {
        val remaining = (debt.remainingAmount - amount).coerceAtLeast(0L)
        debtDao.update(debt.copy(remainingAmount = remaining))
    }

    suspend fun deleteDebt(debt: DebtEntity) = debtDao.delete(debt)

    /** Rentang bulan berjalan, dipakai layar hutang untuk hitung sisa bulan. */
    fun currentMonthRange(now: Long = System.currentTimeMillis()): Period.MonthRange =
        Period.month(now)
}
