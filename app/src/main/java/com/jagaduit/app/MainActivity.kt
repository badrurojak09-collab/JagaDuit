package com.jagaduit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jagaduit.app.ui.debt.DebtScreen
import com.jagaduit.app.ui.debt.DebtViewModel
import com.jagaduit.app.ui.theme.JagaDuitTheme
import com.jagaduit.app.ui.today.TodayScreen
import com.jagaduit.app.ui.today.TodayViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as JagaDuitApp

        setContent {
            JagaDuitTheme {
                var selectedTab by rememberSaveable { mutableIntStateOf(0) }

                val todayViewModel: TodayViewModel =
                    viewModel(factory = TodayViewModel.factory(app))
                val debtViewModel: DebtViewModel =
                    viewModel(factory = DebtViewModel.factory(app))

                val todayState by todayViewModel.uiState.collectAsState()
                val debtState by debtViewModel.uiState.collectAsState()

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Text("🏠") },
                                label = { Text("Hari ini") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Text("💳") },
                                label = { Text("Hutang") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (selectedTab == 0) {
                            TodayScreen(
                                state = todayState,
                                onAddTransaction = todayViewModel::addTransaction,
                                onDeleteTransaction = todayViewModel::deleteTransaction,
                                onSaveBudget = todayViewModel::saveBudgetAndBills,
                                onAddIncome = todayViewModel::addIncome,
                                onDeleteIncome = todayViewModel::deleteIncome
                            )
                        } else {
                            DebtScreen(
                                state = debtState,
                                onAddDebt = debtViewModel::addDebt,
                                onPay = debtViewModel::pay,
                                onDelete = debtViewModel::delete
                            )
                        }
                    }
                }
            }
        }
    }
}
