package com.example.finanseapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.finanseapp.ui.components.ConfirmDialog
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.viewmodel.AuthViewModel
import com.example.finanseapp.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    authViewModel: AuthViewModel,
    onManageCategories: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val darkTheme by settingsViewModel.darkTheme.collectAsState()
    val lastBackup by settingsViewModel.lastBackup.collectAsState()
    val isSyncing by settingsViewModel.isSyncing.collectAsState()
    val message by settingsViewModel.message.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var showSampleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settingsViewModel.refreshLastBackup()
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            try {
                snackbarHostState.showSnackbar(text)
            } finally {
                settingsViewModel.messageShown()
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Ustawienia") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Konto", style = MaterialTheme.typography.titleMedium)
                    Text(authState.email ?: "")
                    authState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedButton(onClick = { showLogoutDialog = true }, enabled = !isSyncing) {
                        Text("Wyloguj")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Synchronizacja i kopia zapasowa", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (lastBackup == 0L) {
                            "Ostatnia kopia z tego urządzenia: brak"
                        } else {
                            "Ostatnia kopia z tego urządzenia: " + DateUtils.formatDateTime(lastBackup)
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (isSyncing) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = { settingsViewModel.uploadBackup() },
                        enabled = !isSyncing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wyślij dane do chmury")
                    }
                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        enabled = !isSyncing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Przywróć dane z chmury")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Wygląd", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = darkTheme,
                                role = Role.Switch,
                                onValueChange = { settingsViewModel.setDarkTheme(it) }
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ciemny motyw", modifier = Modifier.weight(1f))
                        Switch(checked = darkTheme, onCheckedChange = null)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Kategorie", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = onManageCategories) {
                        Text("Zarządzaj kategoriami")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Dane przykładowe", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Wypełnia aplikację przykładowymi transakcjami i budżetami.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = { showSampleDialog = true }, enabled = !isSyncing) {
                        Text("Wczytaj dane przykładowe")
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Wylogować?",
            text = "Dane zostaną usunięte z tego urządzenia. Jeśli chcesz je zachować, " +
                "najpierw wyślij je do chmury.",
            confirmLabel = "Wyloguj",
            onConfirm = {
                showLogoutDialog = false
                authViewModel.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showSampleDialog) {
        ConfirmDialog(
            title = "Wczytać dane przykładowe?",
            text = "Obecne transakcje i budżety zostaną zastąpione danymi przykładowymi.",
            confirmLabel = "Wczytaj",
            onConfirm = {
                showSampleDialog = false
                settingsViewModel.loadSampleData()
            },
            onDismiss = { showSampleDialog = false }
        )
    }

    if (showRestoreDialog) {
        ConfirmDialog(
            title = "Przywrócić dane z chmury?",
            text = "Dane w telefonie zostaną zastąpione kopią z chmury.",
            confirmLabel = "Przywróć",
            onConfirm = {
                showRestoreDialog = false
                settingsViewModel.restoreBackup()
            },
            onDismiss = { showRestoreDialog = false }
        )
    }
}
