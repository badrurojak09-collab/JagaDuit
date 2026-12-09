package com.jagaduit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jagaduit.app.ui.theme.JagaDuitTheme
import com.jagaduit.app.ui.today.TodayScreen
import com.jagaduit.app.ui.today.TodayViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as JagaDuitApp

        setContent {
            JagaDuitTheme {
                val viewModel: TodayViewModel = viewModel(factory = TodayViewModel.factory(app))
                val state by viewModel.uiState.collectAsState()

                TodayScreen(
                    state = state,
                    onAddTransaction = viewModel::addTransaction,
                    onDeleteTransaction = viewModel::deleteTransaction,
                    onSaveBudget = viewModel::saveBudgetAndBills
                )
            }
        }
    }
}
