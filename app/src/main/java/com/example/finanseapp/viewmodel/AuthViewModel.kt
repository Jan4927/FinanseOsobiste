package com.example.finanseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.util.authErrorMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val email: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FinanseApp
    private val cloud = app.cloudRepository
    private val repository = app.repository

    private val _state = MutableStateFlow(
        AuthUiState(isLoggedIn = cloud.isLoggedIn, email = cloud.currentUserEmail)
    )
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        authenticate(register = false, email = email, password = password)
    }

    fun register(email: String, password: String) {
        authenticate(register = true, email = email, password = password)
    }

    private fun authenticate(register: Boolean, email: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                if (register) {
                    cloud.register(email.trim(), password)
                } else {
                    cloud.login(email.trim(), password)
                }
                if (!register && !restoreAfterLogin()) return@launch
                _state.value = AuthUiState(isLoggedIn = true, email = cloud.currentUserEmail)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = authErrorMessage(e))
            }
        }
    }

    private suspend fun restoreAfterLogin(): Boolean {
        return try {
            app.backupManager.restore()
            true
        } catch (e: Exception) {
            cloud.logout()
            _state.value = AuthUiState(error = "Nie udało się pobrać danych z chmury. Spróbuj ponownie")
            false
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                repository.clearAllData()
                repository.ensureDefaultCategories()
                app.settingsStore.lastBackup = 0L
                cloud.logout()
                _state.value = AuthUiState(isLoggedIn = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Nie udało się wylogować. Spróbuj ponownie")
            }
        }
    }
}
