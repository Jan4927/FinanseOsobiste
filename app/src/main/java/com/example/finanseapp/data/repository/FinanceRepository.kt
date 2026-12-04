package com.example.finanseapp.data.repository

import androidx.room.withTransaction
import com.example.finanseapp.data.local.AppDatabase
import com.example.finanseapp.data.local.Budget
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.SampleData
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.defaultCategories
import kotlinx.coroutines.flow.Flow

data class BackupData(
    val categories: List<Category>,
    val transactions: List<Transaction>,
    val budgets: List<Budget>
)

class FinanceRepository(private val database: AppDatabase) {

    private val categoryDao = database.categoryDao()
    private val transactionDao = database.transactionDao()
    private val budgetDao = database.budgetDao()

    val categories: Flow<List<Category>> = categoryDao.getAll()
    val transactions: Flow<List<Transaction>> = transactionDao.getAll()
    val budgets: Flow<List<Budget>> = budgetDao.getAll()

    suspend fun getTransaction(id: Long): Transaction? = transactionDao.getById(id)
    suspend fun addTransaction(transaction: Transaction) = transactionDao.insert(transaction)
    suspend fun updateTransaction(transaction: Transaction) = transactionDao.update(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.delete(transaction)

    suspend fun addCategory(category: Category) = categoryDao.insert(category)
    suspend fun updateCategory(category: Category) = categoryDao.update(category)

    suspend fun deleteCategory(category: Category): Boolean {
        if (transactionDao.countByCategory(category.id) > 0) {
            return false
        }
        categoryDao.delete(category)
        return true
    }

    suspend fun ensureDefaultCategories() {
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(defaultCategories)
        }
    }

    suspend fun addBudget(budget: Budget) = budgetDao.insert(budget)
    suspend fun updateBudget(budget: Budget) = budgetDao.update(budget)
    suspend fun deleteBudget(budget: Budget) = budgetDao.delete(budget)

    suspend fun getBackupData(): BackupData {
        return BackupData(
            categories = categoryDao.getAllOnce(),
            transactions = transactionDao.getAllOnce(),
            budgets = budgetDao.getAllOnce()
        )
    }

    suspend fun replaceAllData(data: BackupData) {
        database.withTransaction {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            categoryDao.deleteAll()
            categoryDao.insertAll(data.categories)
            transactionDao.insertAll(data.transactions)
            budgetDao.insertAll(data.budgets)
        }
    }

    suspend fun loadSampleData() {
        val categories = categoryDao.getAllOnce()
        database.withTransaction {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            transactionDao.insertAll(SampleData.transactions(categories))
            budgetDao.insertAll(SampleData.budgets(categories))
        }
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            categoryDao.deleteAll()
        }
    }
}
