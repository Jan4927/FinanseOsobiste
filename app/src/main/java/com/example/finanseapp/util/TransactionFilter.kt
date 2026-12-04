package com.example.finanseapp.util

import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType

data class TransactionFilter(
    val query: String = "",
    val type: TransactionType? = null,
    val categoryId: Long? = null,
    val month: String? = null
)

object TransactionFilters {

    fun apply(
        transactions: List<Transaction>,
        filter: TransactionFilter,
        categories: List<Category>
    ): List<Transaction> {
        val categoryNames = categories.associate { it.id to it.name }
        val query = filter.query.trim().lowercase()

        return transactions.filter { transaction ->
            val categoryName = categoryNames[transaction.categoryId] ?: ""
            val matchesQuery = query.isEmpty() ||
                transaction.description.lowercase().contains(query) ||
                categoryName.lowercase().contains(query)
            val matchesType = filter.type == null || transaction.type == filter.type
            val matchesCategory = filter.categoryId == null || transaction.categoryId == filter.categoryId
            val matchesMonth = filter.month == null || DateUtils.monthKey(transaction.date) == filter.month

            matchesQuery && matchesType && matchesCategory && matchesMonth
        }
    }
}
