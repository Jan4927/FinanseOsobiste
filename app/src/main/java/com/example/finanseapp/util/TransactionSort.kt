package com.example.finanseapp.util

import com.example.finanseapp.data.local.Transaction

enum class TransactionSort(val label: String) {
    DATE_DESC("Najnowsze"),
    AMOUNT_DESC("Kwota malejąco"),
    AMOUNT_ASC("Kwota rosnąco")
}

object TransactionSorter {

    fun sort(transactions: List<Transaction>, sort: TransactionSort): List<Transaction> {
        return when (sort) {
            TransactionSort.DATE_DESC -> transactions.sortedWith(
                compareByDescending<Transaction> { it.date }.thenByDescending { it.id }
            )
            TransactionSort.AMOUNT_DESC -> transactions.sortedByDescending { it.amount }
            TransactionSort.AMOUNT_ASC -> transactions.sortedBy { it.amount }
        }
    }
}
