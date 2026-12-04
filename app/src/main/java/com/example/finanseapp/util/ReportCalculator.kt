package com.example.finanseapp.util

import com.example.finanseapp.data.local.Budget
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType

data class CategorySum(
    val categoryId: Long,
    val name: String,
    val color: Long,
    val amount: Double
)

data class MonthSummary(
    val month: String,
    val income: Double,
    val expense: Double
)

data class BudgetStatus(
    val budget: Budget,
    val categoryName: String,
    val color: Long,
    val spent: Double
) {
    val remaining: Double
        get() = budget.limitAmount - spent

    val isExceeded: Boolean
        get() = spent > budget.limitAmount

    val progress: Float
        get() {
            if (budget.limitAmount <= 0) return 0f
            return (spent / budget.limitAmount).toFloat().coerceIn(0f, 1f)
        }
}

object ReportCalculator {

    fun totalIncome(transactions: List<Transaction>): Double {
        return transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }

    fun totalExpense(transactions: List<Transaction>): Double {
        return transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    fun balance(transactions: List<Transaction>): Double {
        return totalIncome(transactions) - totalExpense(transactions)
    }

    fun forMonth(transactions: List<Transaction>, month: String): List<Transaction> {
        return transactions.filter { DateUtils.monthKey(it.date) == month }
    }

    fun expensesByCategory(
        transactions: List<Transaction>,
        categories: List<Category>
    ): List<CategorySum> {
        val categoriesById = categories.associateBy { it.id }
        return transactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .map { (categoryId, list) ->
                val category = categoriesById[categoryId]
                CategorySum(
                    categoryId = categoryId,
                    name = category?.name ?: "Brak kategorii",
                    color = category?.color ?: 0xFF757575,
                    amount = list.sumOf { it.amount }
                )
            }
            .sortedByDescending { it.amount }
    }

    fun monthlySummaries(transactions: List<Transaction>, months: List<String>): List<MonthSummary> {
        return months.map { month ->
            val monthTransactions = forMonth(transactions, month)
            MonthSummary(
                month = month,
                income = totalIncome(monthTransactions),
                expense = totalExpense(monthTransactions)
            )
        }
    }

    fun budgetStatuses(
        budgets: List<Budget>,
        transactions: List<Transaction>,
        categories: List<Category>,
        month: String
    ): List<BudgetStatus> {
        val categoriesById = categories.associateBy { it.id }
        val monthExpenses = forMonth(transactions, month).filter { it.type == TransactionType.EXPENSE }

        return budgets
            .filter { it.month == month }
            .map { budget ->
                val category = categoriesById[budget.categoryId]
                BudgetStatus(
                    budget = budget,
                    categoryName = category?.name ?: "Brak kategorii",
                    color = category?.color ?: 0xFF757575,
                    spent = monthExpenses.filter { it.categoryId == budget.categoryId }.sumOf { it.amount }
                )
            }
            .sortedBy { it.categoryName }
    }
}
