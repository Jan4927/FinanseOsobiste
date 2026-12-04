package com.example.finanseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.util.NetworkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FinanseApp

    private val _darkTheme = MutableStateFlow(app.settingsStore.darkTheme)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _lastBackup = MutableStateFlow(app.settingsStore.lastBackup)
    val lastBackup: StateFlow<Long> = _lastBackup.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun messageShown() {
        _message.value = null
    }

    fun setDarkTheme(enabled: Boolean) {
        app.settingsStore.darkTheme = enabled
        _darkTheme.value = enabled
    }

    fun refreshLastBackup() {
        _lastBackup.value = app.settingsStore.lastBackup
    }

    fun loadSampleData() {
        viewModelScope.launch {
            try {
                app.repository.loadSampleData()
                _message.value = "Wczytano dane przykładowe"
            } catch (e: Exception) {
                _message.value = "Nie udało się wczytać danych przykładowych"
            }
        }
    }

    fun uploadBackup() {
        if (!NetworkUtils.isOnline(app)) {
            _message.value = "Brak połączenia z internetem"
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                app.backupManager.upload()
                val now = System.currentTimeMillis()
                app.settingsStore.lastBackup = now
                _lastBackup.value = now
                _message.value = "Kopia zapasowa została zapisana w chmurze"
            } catch (e: Exception) {
                _message.value = "Nie udało się wysłać kopii. Spróbuj ponownie"
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun restoreBackup() {
        if (!NetworkUtils.isOnline(app)) {
            _message.value = "Brak połączenia z internetem"
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val restored = app.backupManager.restore()
                _message.value = if (restored) {
                    "Przywrócono dane z chmury"
                } else {
                    "W chmurze nie ma jeszcze kopii zapasowej"
                }
            } catch (e: Exception) {
                _message.value = "Nie udało się pobrać kopii. Spróbuj ponownie"
            } finally {
                _isSyncing.value = false
            }
        }
    }
}
