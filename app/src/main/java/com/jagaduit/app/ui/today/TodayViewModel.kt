package com.jagaduit.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jagaduit.app.JagaDuitApp
import com.jagaduit.app.data.CategoryEntity
import com.jagaduit.app.data.IncomeEntity
import com.jagaduit.app.data.MoneyRepository
import com.jagaduit.app.data.SettingsStore
import com.jagaduit.app.data.TransactionEntity
import com.jagaduit.app.data.TransactionType
import com.jagaduit.app.domain.DebtCalculator
import com.jagaduit.app.domain.Period
import com.jagaduit.app.domain.SafeToSpendCalculator
import com.jagaduit.app.domain.SafeToSpendInput
import com.jagaduit.app.util.Money
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val safeToSpend: Long = 0L,
    val remaining: Long = 0L,
    /** Uang masuk bulan ini. Nol berarti memakai budget. */
    val incomeThisMonth: Long = 0L,
    val budgetLimit: Long = 0L,
    val funds: Long = 0L,
    val spentThisMonth: Long = 0L,
    val spentToday: Long = 0L,
    val fixedBillsLeft: Long = 0L,
    val debtDueThisMonth: Long = 0L,
    val daysLeft: Int = 0,
    val isOverBudget: Boolean = false,
    val hasFunds: Boolean = false,
    val categories: List<CategoryEntity> = emptyList(),
    val todayTransactions: List<TransactionEntity> = emptyList(),
    /** Uang masuk bulan ini, terbaru di atas. */
    val monthIncomes: List<IncomeEntity> = emptyList(),
    val isLoading: Boolean = true,
    val message: String? = null
)

class TodayViewModel(
    private val repository: MoneyRepository,
    private val settings: SettingsStore,
    private val now: Long = System.currentTimeMillis()
) : ViewModel() {

    private val todayRange = Period.dayRange(now)
    private val monthRange = Period.monthRange(now)
    private val daysLeft = Period.daysLeftInMonth(now)

    private val messageFlow = MutableStateFlow<String?>(null)

    private data class MoneySnapshot(
        val budgetLimit: Long,
        val income: Long,
        val spent: Long,
        val fixedBills: Long,
        val debtDue: Long
    )

    private val moneyFlow = combine(
        repository.observeMonthlyBudget(),
        repository.observeIncomeTotalInRange(monthRange.startInclusive, monthRange.endExclusive),
        repository.observeSpentInRange(monthRange.startInclusive, monthRange.endExclusive),
        settings.fixedBillsLeft,
        repository.observeDebts()
    ) { budget, income, spent, fixedBills, debts ->
        MoneySnapshot(
            budgetLimit = budget?.limitAmount ?: 0L,
            income = income,
            spent = spent,
            fixedBills = fixedBills,
            debtDue = debts.sumOf { debt ->
                DebtCalculator.plan(debt.remainingAmount, debt.finishBy, now).monthlyRequired
            }
        )
    }

    private val contentFlow = combine(
        repository.observeTransactionsInRange(todayRange.startInclusive, todayRange.endExclusive),
        repository.observeCategories(),
        repository.observeIncomeInRange(monthRange.startInclusive, monthRange.endExclusive)
    ) { todayTx, categories, incomes ->
        Triple(todayTx, categories, incomes)
    }

    private val baseState = combine(moneyFlow, contentFlow) { money, content ->
        val (todayTx, categories, incomeList) = content
        // Gaji tidak tetap: pakai uang masuk nyata. Budget hanya cadangan.
        val funds = if (money.income > 0L) money.income else money.budgetLimit
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                funds = funds,
                spent = money.spent,
                fixedBillsLeft = money.fixedBills,
                debtDueThisMonth = money.debtDue,
                daysLeft = daysLeft
            )
        )
        TodayUiState(
            safeToSpend = result.perDay,
            remaining = result.remaining,
            incomeThisMonth = money.income,
            budgetLimit = money.budgetLimit,
            funds = funds,
            spentThisMonth = money.spent,
            spentToday = todayTx.filter { it.type == TransactionType.OUT }.sumOf { it.amount },
            fixedBillsLeft = money.fixedBills,
            debtDueThisMonth = money.debtDue,
            daysLeft = daysLeft,
            isOverBudget = result.isOverBudget,
            hasFunds = funds > 0L,
            categories = categories,
            todayTransactions = todayTx,
            monthIncomes = incomeList,
            isLoading = false
        )
    }

    val uiState: StateFlow<TodayUiState> = combine(baseState, messageFlow) { state, message ->
        state.copy(message = message)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState()
    )

    fun addTransaction(amountText: String, categoryId: Long?, note: String) {
        val amount = Money.parseRupiah(amountText) ?: return
        if (amount <= 0L) return
        val targetCategory = categoryId ?: uiState.value.categories.firstOrNull()?.id ?: return

        viewModelScope.launch {
            repository.addOutgoing(amount = amount, categoryId = targetCategory, note = note.trim())
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch { repository.delete(transaction) }
    }

    fun addIncome(amountText: String, source: String) {
        val amount = Money.parseRupiah(amountText) ?: return
        if (amount <= 0L) return
        viewModelScope.launch {
            repository.addIncome(amount = amount, source = source.ifBlank { "Gaji" })
            messageFlow.value = "Uang masuk dicatat: ${Money.format(amount)}."
        }
    }

    fun deleteIncome(income: IncomeEntity) {
        viewModelScope.launch { repository.deleteIncome(income) }
    }

    fun saveBudgetAndBills(budgetText: String, fixedBillsText: String) {
        val budget = Money.parseRupiah(budgetText) ?: 0L
        val fixedBills = Money.parseRupiah(fixedBillsText) ?: 0L

        viewModelScope.launch {
            if (budget > 0L) repository.saveMonthlyBudget(budget)
            settings.setFixedBillsLeft(fixedBills)
            messageFlow.value = if (budget > 0L) "Budget bulan ini disimpan." else "Isi budget lebih dari nol."
        }
    }

    fun clearMessage() {
        messageFlow.value = null
    }

    companion object {
        fun factory(app: JagaDuitApp): ViewModelProvider.Factory = viewModelFactory {
            initializer { TodayViewModel(app.repository, app.settings) }
        }
    }
}
