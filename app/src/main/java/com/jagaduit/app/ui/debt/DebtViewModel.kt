package com.jagaduit.app.ui.debt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jagaduit.app.JagaDuitApp
import com.jagaduit.app.data.DebtEntity
import com.jagaduit.app.data.MoneyRepository
import com.jagaduit.app.domain.DebtCalculator
import com.jagaduit.app.domain.DebtPlan
import com.jagaduit.app.domain.Period
import com.jagaduit.app.util.Money
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DebtItem(val debt: DebtEntity, val plan: DebtPlan)

data class DebtUiState(
    val items: List<DebtItem> = emptyList(),
    val totalRemaining: Long = 0L,
    val totalMonthlyRequired: Long = 0L,
    val isLoading: Boolean = true
)

class DebtViewModel(
    private val repository: MoneyRepository,
    private val now: Long = System.currentTimeMillis()
) : ViewModel() {

    val uiState: StateFlow<DebtUiState> = repository.observeDebts()
        .map { debts ->
            val items = debts.map { debt ->
                DebtItem(
                    debt = debt,
                    plan = DebtCalculator.plan(debt.remainingAmount, debt.finishBy, now)
                )
            }
            DebtUiState(
                items = items,
                totalRemaining = items.sumOf { it.debt.remainingAmount },
                totalMonthlyRequired = items.sumOf { it.plan.monthlyRequired },
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DebtUiState()
        )

    /**
     * [monthsText] adalah jumlah bulan untuk lunas, termasuk bulan ini.
     * Contoh: "2" berarti lunas paling lambat bulan depan.
     */
    fun addDebt(name: String, remainingText: String, monthsText: String) {
        val remaining = Money.parseRupiah(remainingText) ?: return
        if (remaining <= 0L) return
        val months = monthsText.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 60) ?: 1
        val finishBy = Period.startOfMonthAhead(months - 1, now)

        viewModelScope.launch {
            repository.addDebt(
                name = name.ifBlank { "Hutang" },
                remainingAmount = remaining,
                finishBy = finishBy
            )
        }
    }

    fun pay(debt: DebtEntity, amountText: String) {
        val amount = Money.parseRupiah(amountText) ?: return
        if (amount <= 0L) return
        viewModelScope.launch { repository.payDebt(debt, amount) }
    }

    fun delete(debt: DebtEntity) {
        viewModelScope.launch { repository.deleteDebt(debt) }
    }

    companion object {
        fun factory(app: JagaDuitApp): ViewModelProvider.Factory = viewModelFactory {
            initializer { DebtViewModel(app.repository) }
        }
    }
}
