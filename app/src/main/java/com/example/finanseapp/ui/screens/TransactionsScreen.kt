package com.example.finanseapp.ui.screens

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.ui.components.ConfirmDialog
import com.example.finanseapp.ui.components.EmptyState
import com.example.finanseapp.ui.components.TransactionRow
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.Formatters
import com.example.finanseapp.util.ReportCalculator
import com.example.finanseapp.util.TransactionSort
import com.example.finanseapp.viewmodel.TransactionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val transactions by viewModel.filteredTransactions.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val sort by viewModel.sort.collectAsState()
    val message by viewModel.message.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }
    var categoryMenuOpen by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(uri)
        }
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            try {
                snackbarHostState.showSnackbar(text)
            } finally {
                viewModel.messageShown()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transakcje") },
                actions = {
                    IconButton(onClick = {
                        if (transactions.isEmpty()) {
                            viewModel.showMessage("Brak transakcji do wyeksportowania")
                        } else {
                            try {
                                exportLauncher.launch("transakcje.csv")
                            } catch (e: ActivityNotFoundException) {
                                viewModel.showMessage("Brak aplikacji do zapisu plików")
                            }
                        }
                    }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Eksportuj do CSV")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj transakcję")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = filter.query,
                onValueChange = { viewModel.setQuery(it) },
                label = { Text("Szukaj") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Wyczyść wyszukiwanie")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AssistChip(
                        onClick = {
                            val all = TransactionSort.entries
                            viewModel.setSort(all[(sort.ordinal + 1) % all.size])
                        },
                        label = { Text("Sortuj: " + sort.label) }
                    )
                }
                item {
                    FilterChip(
                        selected = filter.type == null,
                        onClick = { viewModel.setTypeFilter(null) },
                        label = { Text("Wszystkie") }
                    )
                }
                item {
                    FilterChip(
                        selected = filter.type == TransactionType.EXPENSE,
                        onClick = { viewModel.setTypeFilter(TransactionType.EXPENSE) },
                        label = { Text("Wydatki") }
                    )
                }
                item {
                    FilterChip(
                        selected = filter.type == TransactionType.INCOME,
                        onClick = { viewModel.setTypeFilter(TransactionType.INCOME) },
                        label = { Text("Przychody") }
                    )
                }
                item {
                    FilterChip(
                        selected = filter.month != null,
                        onClick = {
                            viewModel.setMonthFilter(
                                if (filter.month == null) DateUtils.currentMonthKey() else null
                            )
                        },
                        label = { Text("Ten miesiąc") }
                    )
                }
                item {
                    val selectedCategory = categories.find { it.id == filter.categoryId }
                    Box {
                        FilterChip(
                            selected = filter.categoryId != null,
                            onClick = { categoryMenuOpen = true },
                            label = { Text(selectedCategory?.name ?: "Kategoria") }
                        )
                        DropdownMenu(
                            expanded = categoryMenuOpen,
                            onDismissRequest = { categoryMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Wszystkie kategorie") },
                                onClick = {
                                    viewModel.setCategoryFilter(null)
                                    categoryMenuOpen = false
                                }
                            )
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        viewModel.setCategoryFilter(category.id)
                                        categoryMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Znaleziono: " + transactions.size + " • Bilans: " +
                    Formatters.money(ReportCalculator.balance(transactions)),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            HorizontalDivider()

            if (transactions.isEmpty()) {
                EmptyState("Brak transakcji spełniających kryteria")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(transactions, key = { it.id }) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            category = categories.find { it.id == transaction.categoryId },
                            onClick = { onEdit(transaction.id) },
                            onDelete = { transactionToDelete = transaction }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    val toDelete = transactionToDelete
    if (toDelete != null) {
        ConfirmDialog(
            title = "Usunąć transakcję?",
            text = "Tej operacji nie można cofnąć.",
            confirmLabel = "Usuń",
            onConfirm = {
                viewModel.deleteTransaction(toDelete)
                transactionToDelete = null
            },
            onDismiss = { transactionToDelete = null }
        )
    }
}
