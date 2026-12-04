package com.example.finanseapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.util.CategorySum
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.MonthSummary
import com.example.finanseapp.util.ReportCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ReportsUiState(
    val month: String,
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val categorySums: List<CategorySum> = emptyList(),
    val monthSummaries: List<MonthSummary> = emptyList()
)

class ReportsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as FinanseApp).repository

    private val _month = MutableStateFlow(DateUtils.currentMonthKey())

    val state: StateFlow<ReportsUiState> =
        combine(repository.transactions, repository.categories, _month) { transactions, categories, month ->
            val monthTransactions = ReportCalculator.forMonth(transactions, month)
            ReportsUiState(
                month = month,
                income = ReportCalculator.totalIncome(monthTransactions),
                expense = ReportCalculator.totalExpense(monthTransactions),
                categorySums = ReportCalculator.expensesByCategory(monthTransactions, categories),
                monthSummaries = ReportCalculator.monthlySummaries(
                    transactions,
                    DateUtils.lastMonths(6, month)
                )
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ReportsUiState(month = DateUtils.currentMonthKey())
        )

    fun previousMonth() {
        _month.value = DateUtils.previousMonth(_month.value)
    }

    fun nextMonth() {
        _month.value = DateUtils.nextMonth(_month.value)
    }
}
