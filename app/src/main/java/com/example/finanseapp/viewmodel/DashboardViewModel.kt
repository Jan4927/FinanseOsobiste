package com.example.finanseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.util.BudgetStatus
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.ReportCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val month: String,
    val totalBalance: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val budgetStatuses: List<BudgetStatus> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as FinanseApp).repository

    val state: StateFlow<DashboardUiState> =
        combine(repository.transactions, repository.categories, repository.budgets) { transactions, categories, budgets ->
            val month = DateUtils.currentMonthKey()
            val monthTransactions = ReportCalculator.forMonth(transactions, month)
            DashboardUiState(
                month = month,
                totalBalance = ReportCalculator.balance(transactions),
                monthIncome = ReportCalculator.totalIncome(monthTransactions),
                monthExpense = ReportCalculator.totalExpense(monthTransactions),
                recentTransactions = transactions.take(5),
                categories = categories,
                budgetStatuses = ReportCalculator.budgetStatuses(budgets, transactions, categories, month)
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DashboardUiState(month = DateUtils.currentMonthKey())
        )
}
