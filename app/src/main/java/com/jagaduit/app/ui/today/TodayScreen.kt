package com.jagaduit.app.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jagaduit.app.data.IncomeEntity
import com.jagaduit.app.data.TransactionEntity
import com.jagaduit.app.util.Money

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: TodayUiState,
    onAddTransaction: (amountText: String, categoryId: Long?, note: String) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onSaveBudget: (budgetText: String, fixedBillsText: String) -> Unit,
    onAddIncome: (amountText: String, source: String) -> Unit,
    onDeleteIncome: (IncomeEntity) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("") }
    var noteText by rememberSaveable { mutableStateOf("") }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showBudgetDialog by rememberSaveable { mutableStateOf(false) }
    var showIncomeDialog by rememberSaveable { mutableStateOf(false) }

    val categoryNames = remember(state.categories) {
        state.categories.associate { it.id to it.name }
    }
    val amount = Money.parseRupiah(amountText) ?: 0L

    if (showBudgetDialog) {
        BudgetDialog(
            currentBudget = state.budgetLimit,
            currentFixedBills = state.fixedBillsLeft,
            onDismiss = { showBudgetDialog = false },
            onSave = { budget, bills ->
                onSaveBudget(budget, bills)
                showBudgetDialog = false
            }
        )
    }

    if (showIncomeDialog) {
        IncomeDialog(
            onDismiss = { showIncomeDialog = false },
            onSave = { incomeAmount, source ->
                onAddIncome(incomeAmount, source)
                showIncomeDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hari ini") },
                actions = {
                    TextButton(onClick = { showBudgetDialog = true }) {
                        Text("Atur budget")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SafeToSpendCard(
                    state = state,
                    onAddIncomeClick = { showIncomeDialog = true }
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Catat pengeluaran", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                amountText = input.filter { it.isDigit() }.take(12)
                            },
                            label = { Text("Nominal") },
                            prefix = { Text("Rp") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        if (state.categories.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.categories, key = { it.id }) { category ->
                                    val isSelected =
                                        (selectedCategoryId ?: state.categories.first().id) == category.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedCategoryId = category.id },
                                        label = { Text("${category.emoji} ${category.name}") }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it.take(60) },
                            label = { Text("Catatan (opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                onAddTransaction(
                                    amountText,
                                    selectedCategoryId ?: state.categories.firstOrNull()?.id,
                                    noteText
                                )
                                amountText = ""
                                noteText = ""
                            },
                            enabled = amount > 0L && state.categories.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("Catat")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Transaksi hari ini", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = Money.format(state.spentToday),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (state.todayTransactions.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada transaksi hari ini.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(state.todayTransactions, key = { it.id }) { transaction ->
                TransactionRow(
                    transaction = transaction,
                    categoryName = categoryNames[transaction.categoryId] ?: "Lainnya",
                    onDelete = { onDeleteTransaction(transaction) }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Uang masuk bulan ini", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = Money.format(state.incomeThisMonth),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (state.monthIncomes.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada uang masuk bulan ini.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(state.monthIncomes, key = { it.id }) { income ->
                IncomeRow(
                    income = income,
                    onDelete = { onDeleteIncome(income) }
                )
            }
        }
    }
}

@Composable
private fun IncomeRow(
    income: IncomeEntity,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(income.source, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text(
                text = "+" + Money.format(income.amount),
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onDelete) { Text("Hapus") }
        }
    }
}

@Composable
private fun SafeToSpendCard(
    state: TodayUiState,
    onAddIncomeClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (state.isOverBudget) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Angka aman hari ini", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                text = Money.format(state.safeToSpend),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            if (!state.hasFunds) {
                Text("Belum ada uang masuk bulan ini dan budget belum diatur.")
            } else {
                val fundsLabel = if (state.incomeThisMonth > 0L) {
                    "Uang masuk bulan ini"
                } else {
                    "Budget bulan ini"
                }
                Text("$fundsLabel: ${Money.format(state.funds)}")
                Text("Sisa ${Money.format(state.remaining)} · ${state.daysLeft} hari lagi")
                if (state.fixedBillsLeft > 0L) {
                    Text("Tagihan wajib belum dibayar: ${Money.format(state.fixedBillsLeft)}")
                }
                if (state.debtDueThisMonth > 0L) {
                    Text("Angsuran hutang bulan ini: ${Money.format(state.debtDueThisMonth)}")
                }
                if (state.isOverBudget) {
                    Text("Uang bulan ini sudah habis.", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = onAddIncomeClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("+ Catat uang masuk")
            }
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: TransactionEntity,
    categoryName: String,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(categoryName, fontWeight = FontWeight.Medium)
                if (transaction.note.isNotBlank()) {
                    Text(
                        transaction.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "-" + Money.format(transaction.amount),
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onDelete) { Text("Hapus") }
        }
    }
}

@Composable
private fun BudgetDialog(
    currentBudget: Long,
    currentFixedBills: Long,
    onDismiss: () -> Unit,
    onSave: (budgetText: String, billsText: String) -> Unit
) {
    var budgetText by remember {
        mutableStateOf(if (currentBudget > 0L) currentBudget.toString() else "")
    }
    var billsText by remember {
        mutableStateOf(if (currentFixedBills > 0L) currentFixedBills.toString() else "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur budget bulan ini") },
        text = {
            Column {
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it.filter { c -> c.isDigit() }.take(12) },
                    label = { Text("Budget bulanan") },
                    prefix = { Text("Rp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = billsText,
                    onValueChange = { billsText = it.filter { c -> c.isDigit() }.take(12) },
                    label = { Text("Tagihan wajib belum dibayar") },
                    prefix = { Text("Rp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                Text(
                    "Angka aman = (uang tersedia - pengeluaran - tagihan - angsuran hutang) / hari tersisa.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(budgetText, billsText) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun IncomeDialog(
    onDismiss: () -> Unit,
    onSave: (amountText: String, source: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var sourceText by remember { mutableStateOf("Gaji") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat uang masuk") },
        text = {
            Column {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() }.take(12) },
                    label = { Text("Nominal") },
                    prefix = { Text("Rp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = sourceText,
                    onValueChange = { sourceText = it.take(30) },
                    label = { Text("Sumber (gaji, bonus, dll)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(amountText, sourceText) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
