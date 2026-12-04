package com.example.finanseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as FinanseApp).repository

    val categories: StateFlow<List<Category>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun messageShown() {
        _message.value = null
    }

    fun addCategory(name: String, type: TransactionType, color: Long) {
        viewModelScope.launch {
            try {
                repository.addCategory(Category(name = name.trim(), type = type, color = color))
                _message.value = "Dodano kategorię"
            } catch (e: Exception) {
                _message.value = "Nie udało się dodać kategorii"
            }
        }
    }

    fun updateCategory(category: Category, name: String, color: Long) {
        viewModelScope.launch {
            try {
                repository.updateCategory(category.copy(name = name.trim(), color = color))
                _message.value = "Zapisano kategorię"
            } catch (e: Exception) {
                _message.value = "Nie udało się zapisać kategorii"
            }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            try {
                val deleted = repository.deleteCategory(category)
                _message.value = if (deleted) {
                    "Usunięto kategorię"
                } else {
                    "Nie można usunąć kategorii, która ma transakcje"
                }
            } catch (e: Exception) {
                _message.value = "Nie udało się usunąć kategorii"
            }
        }
    }
}
