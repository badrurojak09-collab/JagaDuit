package com.jagaduit.app.ui.debt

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.jagaduit.app.data.DebtEntity
import com.jagaduit.app.util.Money

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtScreen(
    state: DebtUiState,
    onAddDebt: (name: String, remainingText: String, monthsText: String) -> Unit,
    onPay: (debt: DebtEntity, amountText: String) -> Unit,
    onDelete: (debt: DebtEntity) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var payingDebtId by rememberSaveable { mutableStateOf<Long?>(null) }

    val payingDebt = state.items.firstOrNull { it.debt.id == payingDebtId }?.debt

    if (showAddDialog) {
        AddDebtDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, remaining, months ->
                onAddDebt(name, remaining, months)
                showAddDialog = false
            }
        )
    }

    if (payingDebt != null) {
        PayDebtDialog(
            debt = payingDebt,
            onDismiss = { payingDebtId = null },
            onSave = { amount ->
                onPay(payingDebt, amount)
                payingDebtId = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hutang") },
                actions = {
                    TextButton(onClick = { showAddDialog = true }) { Text("Tambah") }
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Total sisa hutang", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = Money.format(state.totalRemaining),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Wajib dibayar bulan ini: " +
                                Money.format(state.totalMonthlyRequired)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Angsuran dihitung dari sisa dibagi sisa bulan sampai tenggat.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Tambah hutang")
                }
            }

            if (!state.isLoading && state.items.isEmpty()) {
                item {
                    Text(
                        "Belum ada hutang.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            items(state.items, key = { it.debt.id }) { item ->
                DebtRow(
                    item = item,
                    onPay = { payingDebtId = item.debt.id },
                    onDelete = { onDelete(item.debt) }
                )
            }
        }
    }
}

@Composable
private fun DebtRow(
    item: DebtItem,
    onPay: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.debt.name, fontWeight = FontWeight.Medium)
                Text(
                    text = if (item.plan.remaining <= 0L) "Lunas" else "Sisa ${Money.format(item.plan.remaining)}",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (item.plan.remaining <= 0L) {
                    "Tidak ada sisa."
                } else {
                    "${item.plan.monthsLeft} bulan lagi · wajib " +
                        "${Money.format(item.plan.monthlyRequired)}/bulan"
                },
                style = MaterialTheme.typography.bodySmall
            )
            if (item.plan.isOverdue && item.plan.remaining > 0L) {
                Text(
                    "Tenggat sudah lewat.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDelete) { Text("Hapus") }
                TextButton(onClick = onPay, enabled = item.plan.remaining > 0L) {
                    Text("Bayar")
                }
            }
        }
    }
}

@Composable
private fun AddDebtDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, remainingText: String, monthsText: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var remaining by remember { mutableStateOf("") }
    var months by remember { mutableIntStateOf(2) }
    var monthsText by remember { mutableStateOf("2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah hutang") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Nama hutang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = remaining,
                    onValueChange = { remaining = it.filter { c -> c.isDigit() }.take(12) },
                    label = { Text("Sisa hutang") },
                    prefix = { Text("Rp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = monthsText,
                    onValueChange = {
                        monthsText = it.filter { c -> c.isDigit() }.take(2)
                        months = monthsText.toIntOrNull() ?: 1
                    },
                    label = { Text("Lunas dalam (bulan)") },
                    supportingText = { Text("Termasuk bulan ini. Contoh: 2 = bulan ini dan bulan depan.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Angsuran wajib dihitung otomatis tiap bulan.",
                    style = MaterialTheme.typography.bodySmall
                )
                // months dibaca agar negara bagian tetap sinkron dengan teks.
                if (months < 1) {
                    Text("Minimal 1 bulan.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, remaining, monthsText) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun PayDebtDialog(
    debt: DebtEntity,
    onDismiss: () -> Unit,
    onSave: (amountText: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bayar ${debt.name}") },
        text = {
            Column {
                Text("Sisa: ${Money.format(debt.remainingAmount)}")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() }.take(12) },
                    label = { Text("Nominal bayar") },
                    prefix = { Text("Rp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(amountText) }) { Text("Bayar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
