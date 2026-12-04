package com.example.finanseapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.ui.components.ColorDot
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.Formatters
import com.example.finanseapp.util.Validators
import com.example.finanseapp.viewmodel.TransactionFormData
import com.example.finanseapp.viewmodel.TransactionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    viewModel: TransactionsViewModel,
    transactionId: Long,
    onBack: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val editedTransaction by viewModel.editedTransaction.collectAsState()
    val isEdit = transactionId != -1L

    LaunchedEffect(transactionId) {
        if (isEdit) {
            viewModel.loadTransaction(transactionId)
        }
    }

    val initial = if (isEdit) editedTransaction?.takeIf { it.id == transactionId } else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edytuj transakcję" else "Nowa transakcja") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
                    }
                }
            )
        }
    ) { padding ->
        if (isEdit && initial == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            TransactionForm(
                categories = categories,
                initial = initial,
                onSave = { data ->
                    viewModel.saveTransaction(if (isEdit) transactionId else null, data)
                    onBack()
                },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionForm(
    categories: List<Category>,
    initial: Transaction?,
    onSave: (TransactionFormData) -> Unit,
    modifier: Modifier = Modifier
) {
    var amountText by rememberSaveable { mutableStateOf(initial?.let { Formatters.amountInput(it.amount) } ?: "") }
    var type by rememberSaveable { mutableStateOf(initial?.type ?: TransactionType.EXPENSE) }
    var categoryId by rememberSaveable { mutableStateOf(initial?.categoryId) }
    var description by rememberSaveable { mutableStateOf(initial?.description ?: "") }
    var date by rememberSaveable { mutableStateOf(initial?.date ?: DateUtils.todayMillis()) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val amountError = if (showErrors) Validators.validateAmount(amountText) else null
    val categoryError = if (showErrors) Validators.validateCategory(categoryId) else null
    val descriptionError = Validators.validateDescription(description)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = type == TransactionType.EXPENSE,
                onClick = {
                    if (type != TransactionType.EXPENSE) {
                        type = TransactionType.EXPENSE
                        categoryId = null
                    }
                },
                label = { Text("Wydatek") }
            )
            FilterChip(
                selected = type == TransactionType.INCOME,
                onClick = {
                    if (type != TransactionType.INCOME) {
                        type = TransactionType.INCOME
                        categoryId = null
                    }
                },
                label = { Text("Przychód") }
            )
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Kwota (zł)") },
            singleLine = true,
            isError = amountError != null,
            supportingText = { if (amountError != null) Text(amountError) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("amountField")
        )

        Text("Kategoria", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories.filter { it.type == type }, key = { it.id }) { category ->
                FilterChip(
                    selected = categoryId == category.id,
                    onClick = { categoryId = category.id },
                    label = { Text(category.name) },
                    leadingIcon = { ColorDot(color = category.color) }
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

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Opis (opcjonalnie)") },
            isError = descriptionError != null,
            supportingText = {
                Text(descriptionError ?: (description.length.toString() + "/" + Validators.MAX_DESCRIPTION_LENGTH))
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("descriptionField")
        )

        OutlinedButton(onClick = { showDatePicker = true }) {
            Icon(Icons.Default.DateRange, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Data: " + DateUtils.formatDate(date))
        }

        Button(
            onClick = {
                showErrors = true
                val selectedCategory = categoryId
                val amount = Validators.parseAmount(amountText)
                val valid = Validators.validateAmount(amountText) == null &&
                    Validators.validateDescription(description) == null
                if (valid && amount != null && selectedCategory != null) {
                    onSave(
                        TransactionFormData(
                            amount = amount,
                            type = type,
                            categoryId = selectedCategory,
                            description = description.trim(),
                            date = date
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("saveButton")
        ) {
            Text("Zapisz")
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val selected = pickerState.selectedDateMillis
                    if (selected != null) {
                        date = selected
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Anuluj") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
