package com.example.finanseapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.ui.components.ColorDot
import com.example.finanseapp.ui.components.ConfirmDialog
import com.example.finanseapp.ui.components.EmptyState
import com.example.finanseapp.ui.components.MonthSelector
import com.example.finanseapp.util.BudgetStatus
import com.example.finanseapp.util.Formatters
import com.example.finanseapp.util.Validators
import com.example.finanseapp.viewmodel.BudgetsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(viewModel: BudgetsViewModel) {
    val state by viewModel.state.collectAsState()
    val message by viewModel.message.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showAddDialog by remember { mutableStateOf(false) }
    var budgetToEdit by remember { mutableStateOf<BudgetStatus?>(null) }
    var budgetToDelete by remember { mutableStateOf<BudgetStatus?>(null) }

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
        topBar = { TopAppBar(title = { Text("Budżety") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj budżet")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            MonthSelector(
                monthKey = state.month,
                onPrevious = { viewModel.previousMonth() },
                onNext = { viewModel.nextMonth() }
            )

            if (state.statuses.isEmpty()) {
                EmptyState("Brak budżetów w tym miesiącu.\nDodaj pierwszy przyciskiem +")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.statuses, key = { it.budget.id }) { status ->
                        BudgetCard(
                            status = status,
                            onEdit = { budgetToEdit = status },
                            onDelete = { budgetToDelete = status }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        BudgetDialog(
            title = "Nowy budżet",
            categories = state.availableCategories,
            initialLimit = "",
            onDismiss = { showAddDialog = false },
            onSave = { categoryId, limit ->
                if (categoryId != null) {
                    viewModel.addBudget(categoryId, limit)
                }
                showAddDialog = false
            }
        )
    }

    val toEdit = budgetToEdit
    if (toEdit != null) {
        BudgetDialog(
            title = "Budżet: " + toEdit.categoryName,
            categories = null,
            initialLimit = Formatters.amountInput(toEdit.budget.limitAmount),
            onDismiss = { budgetToEdit = null },
            onSave = { _, limit ->
                viewModel.updateBudget(toEdit.budget, limit)
                budgetToEdit = null
            }
        )
    }

    val toDelete = budgetToDelete
    if (toDelete != null) {
        ConfirmDialog(
            title = "Usunąć budżet?",
            text = "Budżet kategorii " + toDelete.categoryName + " zostanie usunięty.",
            confirmLabel = "Usuń",
            onConfirm = {
                viewModel.deleteBudget(toDelete.budget)
                budgetToDelete = null
            },
            onDismiss = { budgetToDelete = null }
        )
    }
}

@Composable
private fun BudgetCard(
    status: BudgetStatus,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val barColor = if (status.isExceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorDot(color = status.color)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    status.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edytuj budżet")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Usuń budżet")
                }
            }
            LinearProgressIndicator(
                progress = { status.progress },
                color = barColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Wydano " + Formatters.money(status.spent) + " z " + Formatters.money(status.budget.limitAmount)
            )
            Text(
                text = if (status.isExceeded) {
                    "Przekroczono o " + Formatters.money(-status.remaining)
                } else {
                    "Zostało " + Formatters.money(status.remaining)
                },
                color = barColor,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun BudgetDialog(
    title: String,
    categories: List<Category>?,
    initialLimit: String,
    onDismiss: () -> Unit,
    onSave: (Long?, Double) -> Unit
) {
    var limitText by rememberSaveable { mutableStateOf(initialLimit) }
    var categoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val limitError = if (showErrors) Validators.validateAmount(limitText) else null
    val categoryError = if (showErrors && categories != null) Validators.validateCategory(categoryId) else null
    val noCategories = categories != null && categories.isEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (noCategories) {
                    Text("Wszystkie kategorie wydatków mają już budżet w tym miesiącu.")
                } else {
                    if (categories != null) {
                        Text("Kategoria", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories, key = { it.id }) { category ->
                                FilterChip(
                                    selected = categoryId == category.id,
                                    onClick = { categoryId = category.id },
                                    label = { Text(category.name) }
                                )
                            }
                        }
                        if (categoryError != null) {
                            Text(
                                categoryError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { limitText = it },
                        label = { Text("Limit miesięczny (zł)") },
                        singleLine = true,
                        isError = limitError != null,
                        supportingText = { if (limitError != null) Text(limitError) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }
        },
        confirmButton = {
            if (!noCategories) {
                TextButton(onClick = {
                    showErrors = true
                    val limit = Validators.parseAmount(limitText)
                    val valid = Validators.validateAmount(limitText) == null &&
                        (categories == null || categoryId != null)
                    if (valid && limit != null) {
                        onSave(categoryId, limit)
                    }
                }) { Text("Zapisz") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (noCategories) "Zamknij" else "Anuluj") }
        }
    )
}
