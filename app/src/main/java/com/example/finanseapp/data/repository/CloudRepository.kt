package com.example.finanseapp.data.repository

import com.example.finanseapp.data.local.Budget
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

class CloudRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    val currentUserEmail: String?
        get() = auth.currentUser?.email

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun register(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    fun logout() {
        auth.signOut()
    }

    private fun userDocument(): DocumentReference {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Użytkownik nie jest zalogowany")
        return firestore.collection("users").document(uid)
    }

    suspend fun uploadBackup(data: BackupData) {
        val user = userDocument()

        val categories = data.categories.map { category ->
            category.id.toString() to mapOf<String, Any>(
                "name" to category.name,
                "type" to category.type.name,
                "color" to category.color
            )
        }
        val transactions = data.transactions.map { transaction ->
            transaction.id.toString() to mapOf<String, Any>(
                "amount" to transaction.amount,
                "type" to transaction.type.name,
                "categoryId" to transaction.categoryId,
                "description" to transaction.description,
                "date" to transaction.date
            )
        }
        val budgets = data.budgets.map { budget ->
            budget.id.toString() to mapOf<String, Any>(
                "categoryId" to budget.categoryId,
                "month" to budget.month,
                "limitAmount" to budget.limitAmount
            )
        }

        replaceCollection(user.collection("categories"), categories)
        replaceCollection(user.collection("transactions"), transactions)
        replaceCollection(user.collection("budgets"), budgets)
    }

    private suspend fun replaceCollection(
        collection: CollectionReference,
        items: List<Pair<String, Map<String, Any>>>
    ) {
        val newIds = items.map { it.first }.toSet()
        val oldDocuments = collection.get(Source.SERVER).await().documents
        for (document in oldDocuments) {
            if (document.id !in newIds) {
                document.reference.delete().await()
            }
        }
        for (chunk in items.chunked(400)) {
            val batch = firestore.batch()
            for ((id, values) in chunk) {
                batch.set(collection.document(id), values)
            }
            batch.commit().await()
        }
    }

    suspend fun downloadBackup(): BackupData {
        val user = userDocument()

        val categories = user.collection("categories").get(Source.SERVER).await()
            .documents.mapNotNull { document ->
                val id = document.id.toLongOrNull() ?: return@mapNotNull null
                val name = document.getString("name") ?: return@mapNotNull null
                Category(
                    id = id,
                    name = name,
                    type = parseType(document.getString("type")),
                    color = document.getLong("color") ?: 0xFF757575
                )
            }
        val categoryIds = categories.map { it.id }.toSet()

        val transactions = user.collection("transactions").get(Source.SERVER).await()
            .documents.mapNotNull { document ->
                val id = document.id.toLongOrNull() ?: return@mapNotNull null
                val amount = document.getDouble("amount") ?: return@mapNotNull null
                val categoryId = document.getLong("categoryId") ?: return@mapNotNull null
                val date = document.getLong("date") ?: return@mapNotNull null
                if (categoryId !in categoryIds) return@mapNotNull null
                Transaction(
                    id = id,
                    amount = amount,
                    type = parseType(document.getString("type")),
                    categoryId = categoryId,
                    description = document.getString("description") ?: "",
                    date = date
                )
            }

        val budgets = user.collection("budgets").get(Source.SERVER).await()
            .documents.mapNotNull { document ->
                val id = document.id.toLongOrNull() ?: return@mapNotNull null
                val categoryId = document.getLong("categoryId") ?: return@mapNotNull null
                val month = document.getString("month") ?: return@mapNotNull null
                val limit = document.getDouble("limitAmount") ?: return@mapNotNull null
                if (categoryId !in categoryIds) return@mapNotNull null
                Budget(id = id, categoryId = categoryId, month = month, limitAmount = limit)
            }

        return BackupData(categories, transactions, budgets)
    }

    private fun parseType(value: String?): TransactionType {
        return if (value == TransactionType.INCOME.name) TransactionType.INCOME else TransactionType.EXPENSE
    }
}
