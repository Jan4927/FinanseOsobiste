package com.example.finanseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.data.local.Budget
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.util.BudgetStatus
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.ReportCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetsUiState(
    val month: String,
    val statuses: List<BudgetStatus> = emptyList(),
    val availableCategories: List<Category> = emptyList()
)

class BudgetsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as FinanseApp).repository

    private val _month = MutableStateFlow(DateUtils.currentMonthKey())

    val state: StateFlow<BudgetsUiState> =
        combine(
            repository.budgets,
            repository.transactions,
            repository.categories,
            _month
        ) { budgets, transactions, categories, month ->
            val statuses = ReportCalculator.budgetStatuses(budgets, transactions, categories, month)
            val usedCategoryIds = statuses.map { it.budget.categoryId }.toSet()
            BudgetsUiState(
                month = month,
                statuses = statuses,
                availableCategories = categories.filter {
                    it.type == TransactionType.EXPENSE && it.id !in usedCategoryIds
                }
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            BudgetsUiState(month = DateUtils.currentMonthKey())
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun messageShown() {
        _message.value = null
    }

    fun previousMonth() {
        _month.value = DateUtils.previousMonth(_month.value)
    }

    fun nextMonth() {
        _month.value = DateUtils.nextMonth(_month.value)
    }

    fun addBudget(categoryId: Long, limit: Double) {
        viewModelScope.launch {
            try {
                repository.addBudget(
                    Budget(categoryId = categoryId, month = _month.value, limitAmount = limit)
                )
                _message.value = "Dodano budżet"
            } catch (e: Exception) {
                _message.value = "Nie udało się dodać budżetu"
            }
        }
    }

    fun updateBudget(budget: Budget, limit: Double) {
        viewModelScope.launch {
            try {
                repository.updateBudget(budget.copy(limitAmount = limit))
                _message.value = "Zapisano budżet"
            } catch (e: Exception) {
                _message.value = "Nie udało się zapisać budżetu"
            }
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                repository.deleteBudget(budget)
                _message.value = "Usunięto budżet"
            } catch (e: Exception) {
                _message.value = "Nie udało się usunąć budżetu"
            }
        }
    }
}
