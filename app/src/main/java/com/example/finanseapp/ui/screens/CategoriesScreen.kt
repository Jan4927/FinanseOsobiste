package com.example.finanseapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.data.local.categoryColors
import com.example.finanseapp.ui.components.ColorDot
import com.example.finanseapp.ui.components.ConfirmDialog
import com.example.finanseapp.util.Validators
import com.example.finanseapp.viewmodel.CategoriesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel,
    onBack: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val message by viewModel.message.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showAddDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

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
                title = { Text("Kategorie") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj kategorię")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            items(categories, key = { it.id }) { category ->
                ListItem(
                    leadingContent = { ColorDot(color = category.color) },
                    headlineContent = { Text(category.name) },
                    supportingContent = {
                        Text(if (category.type == TransactionType.INCOME) "Przychód" else "Wydatek")
                    },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { categoryToEdit = category }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edytuj kategorię")
                            }
                            IconButton(onClick = { categoryToDelete = category }) {
                                Icon(Icons.Default.Delete, contentDescription = "Usuń kategorię")
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    if (showAddDialog) {
        CategoryDialog(
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, type, color ->
                viewModel.addCategory(name, type, color)
                showAddDialog = false
            }
        )
    }

    val toEdit = categoryToEdit
    if (toEdit != null) {
        CategoryDialog(
            initial = toEdit,
            onDismiss = { categoryToEdit = null },
            onSave = { name, _, color ->
                viewModel.updateCategory(toEdit, name, color)
                categoryToEdit = null
            }
        )
    }

    val toDelete = categoryToDelete
    if (toDelete != null) {
        ConfirmDialog(
            title = "Usunąć kategorię?",
            text = "Kategoria " + toDelete.name + " zostanie usunięta razem ze swoimi budżetami.",
            confirmLabel = "Usuń",
            onConfirm = {
                viewModel.deleteCategory(toDelete)
                categoryToDelete = null
            },
            onDismiss = { categoryToDelete = null }
        )
    }
}

@Composable
private fun CategoryDialog(
    initial: Category?,
    onDismiss: () -> Unit,
    onSave: (String, TransactionType, Long) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var type by rememberSaveable { mutableStateOf(initial?.type ?: TransactionType.EXPENSE) }
    var color by rememberSaveable { mutableStateOf(initial?.color ?: categoryColors[0]) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val nameError = if (showErrors) Validators.validateCategoryName(name) else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nowa kategoria" else "Edytuj kategorię") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nazwa") },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = { if (nameError != null) Text(nameError) }
                )

                if (initial == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = type == TransactionType.EXPENSE,
                            onClick = { type = TransactionType.EXPENSE },
                            label = { Text("Wydatek") }
                        )
                        FilterChip(
                            selected = type == TransactionType.INCOME,
                            onClick = { type = TransactionType.INCOME },
                            label = { Text("Przychód") }
                        )
                    }
                }

                Text("Kolor", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(categoryColors) { index, colorOption ->
                        val selected = colorOption == color
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(colorOption))
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { color = colorOption }
                                .semantics {
                                    contentDescription = "Kolor " + (index + 1) +
                                        if (selected) " (wybrany)" else ""
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                showErrors = true
                if (Validators.validateCategoryName(name) == null) {
                    onSave(name, type, color)
                }
            }) { Text("Zapisz") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj") }
        }
    )
}
