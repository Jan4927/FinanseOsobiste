package com.example.finanseapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finanseapp.ui.components.EmptyState
import com.example.finanseapp.ui.components.SummaryRow
import com.example.finanseapp.ui.components.TransactionRow
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.Formatters
import com.example.finanseapp.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val exceededBudgets = state.budgetStatuses.filter { it.isExceeded }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pulpit") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTransaction) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj transakcję")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Saldo całkowite", style = MaterialTheme.typography.labelLarge)
                        Text(
                            Formatters.money(state.totalBalance),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (state.totalBalance < 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            DateUtils.monthLabel(state.month),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        SummaryRow(income = state.monthIncome, expense = state.monthExpense)
                    }
                }
            }

            items(exceededBudgets, key = { "budget-" + it.budget.id }) { status ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Text(
                        text = "Przekroczono budżet: " + status.categoryName +
                            " (" + Formatters.money(status.spent) + " z " +
                            Formatters.money(status.budget.limitAmount) + ")",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item {
                Text(
                    "Ostatnie transakcje",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                )
            }

            if (state.recentTransactions.isEmpty()) {
                item {
                    EmptyState("Nie masz jeszcze żadnych transakcji.\nDodaj pierwszą przyciskiem +")
                }
            }

            items(state.recentTransactions, key = { it.id }) { transaction ->
                TransactionRow(
                    transaction = transaction,
                    category = state.categories.find { it.id == transaction.categoryId },
                    onClick = { onEditTransaction(transaction.id) }
                )
                HorizontalDivider()
            }
        }
    }
}
