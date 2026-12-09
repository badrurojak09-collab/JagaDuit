package com.jagaduit.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jagaduit.app.JagaDuitApp
import com.jagaduit.app.data.CategoryEntity
import com.jagaduit.app.data.MoneyRepository
import com.jagaduit.app.data.SettingsStore
import com.jagaduit.app.data.TransactionEntity
import com.jagaduit.app.data.TransactionType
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
    val budgetLimit: Long = 0L,
    val spentThisMonth: Long = 0L,
    val spentToday: Long = 0L,
    val fixedBillsLeft: Long = 0L,
    val daysLeft: Int = 0,
    val isOverBudget: Boolean = false,
    val hasBudget: Boolean = false,
    val categories: List<CategoryEntity> = emptyList(),
    val todayTransactions: List<TransactionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val message: String? = null
)

class TodayViewModel(
    private val repository: MoneyRepository,
    private val settings: SettingsStore,
    now: Long = System.currentTimeMillis()
) : ViewModel() {

    private val todayRange = Period.dayRange(now)
    private val monthRange = Period.monthRange(now)
    private val daysLeft = Period.daysLeftInMonth(now)

    private val messageFlow = MutableStateFlow<String?>(null)

    private val baseState = combine(
        repository.observeMonthlyBudget(),
        repository.observeSpentInRange(monthRange.startInclusive, monthRange.endExclusive),
        repository.observeTransactionsInRange(todayRange.startInclusive, todayRange.endExclusive),
        repository.observeCategories(),
        settings.fixedBillsLeft
    ) { budget, spentMonth, todayTx, categories, fixedBills ->
        val limit = budget?.limitAmount ?: 0L
        val result = SafeToSpendCalculator.calculate(
            SafeToSpendInput(
                budgetLimit = limit,
                spent = spentMonth,
                fixedBillsLeft = fixedBills,
                daysLeft = daysLeft
            )
        )
        TodayUiState(
            safeToSpend = result.perDay,
            remaining = result.remaining,
            budgetLimit = limit,
            spentThisMonth = spentMonth,
            spentToday = todayTx.filter { it.type == TransactionType.OUT }.sumOf { it.amount },
            fixedBillsLeft = fixedBills,
            daysLeft = daysLeft,
            isOverBudget = result.isOverBudget,
            hasBudget = budget != null,
            categories = categories,
            todayTransactions = todayTx,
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
