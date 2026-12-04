package com.example.finanseapp.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finanseapp.FinanseApp
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.util.CsvExporter
import com.example.finanseapp.util.TransactionFilter
import com.example.finanseapp.util.TransactionFilters
import com.example.finanseapp.util.TransactionSort
import com.example.finanseapp.util.TransactionSorter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

data class TransactionFormData(
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val description: String,
    val date: Long
)

class TransactionsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as FinanseApp).repository

    val categories: StateFlow<List<Category>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _filter = MutableStateFlow(TransactionFilter())
    val filter: StateFlow<TransactionFilter> = _filter.asStateFlow()

    private val _sort = MutableStateFlow(TransactionSort.DATE_DESC)
    val sort: StateFlow<TransactionSort> = _sort.asStateFlow()

    val filteredTransactions: StateFlow<List<Transaction>> =
        combine(repository.transactions, repository.categories, _filter, _sort) { transactions, categories, filter, sort ->
            val filtered = TransactionFilters.apply(transactions, filter, categories)
            TransactionSorter.sort(filtered, sort)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _editedTransaction = MutableStateFlow<Transaction?>(null)
    val editedTransaction: StateFlow<Transaction?> = _editedTransaction.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun messageShown() {
        _message.value = null
    }

    fun setQuery(query: String) {
        _filter.value = _filter.value.copy(query = query)
    }

    fun setTypeFilter(type: TransactionType?) {
        _filter.value = _filter.value.copy(type = type)
    }

    fun setCategoryFilter(categoryId: Long?) {
        _filter.value = _filter.value.copy(categoryId = categoryId)
    }

    fun setMonthFilter(month: String?) {
        _filter.value = _filter.value.copy(month = month)
    }

    fun setSort(sort: TransactionSort) {
        _sort.value = sort
    }

    fun loadTransaction(id: Long) {
        if (_editedTransaction.value?.id == id) return
        _editedTransaction.value = null
        viewModelScope.launch {
            try {
                _editedTransaction.value = repository.getTransaction(id)
            } catch (e: Exception) {
                _message.value = "Nie udało się wczytać transakcji"
            }
        }
    }

    fun saveTransaction(id: Long?, data: TransactionFormData) {
        viewModelScope.launch {
            try {
                val transaction = Transaction(
                    id = id ?: 0,
                    amount = data.amount,
                    type = data.type,
                    categoryId = data.categoryId,
                    description = data.description,
                    date = data.date
                )
                if (id == null) {
                    repository.addTransaction(transaction)
                    _message.value = "Dodano transakcję"
                } else {
                    repository.updateTransaction(transaction)
                    _editedTransaction.value = null
                    _message.value = "Zapisano zmiany"
                }
            } catch (e: Exception) {
                _message.value = "Nie udało się zapisać transakcji"
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(transaction)
                _message.value = "Usunięto transakcję"
            } catch (e: Exception) {
                _message.value = "Nie udało się usunąć transakcji"
            }
        }
    }

    fun exportCsv(uri: Uri) {
        val transactions = filteredTransactions.value
        val csv = CsvExporter.buildCsv(transactions, categories.value)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val stream = getApplication<Application>().contentResolver.openOutputStream(uri)
                        ?: throw IOException("Nie można otworzyć pliku")
                    stream.use {
                        it.write(("﻿" + csv).toByteArray(Charsets.UTF_8))
                    }
                }
                _message.value = "Wyeksportowano transakcje: ${transactions.size}"
            } catch (e: Exception) {
                _message.value = "Nie udało się zapisać pliku CSV"
            }
        }
    }

    fun showMessage(text: String) {
        _message.value = text
    }
}
