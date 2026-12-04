package com.example.finanseapp.util

import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType

object CsvExporter {

    const val HEADER = "Data;Typ;Kategoria;Opis;Kwota"

    fun buildCsv(transactions: List<Transaction>, categories: List<Category>): String {
        val categoryNames = categories.associate { it.id to it.name }
        val builder = StringBuilder()
        builder.append(HEADER).append("\n")

        for (transaction in transactions) {
            val row = listOf(
                DateUtils.formatDate(transaction.date),
                if (transaction.type == TransactionType.INCOME) "Przychód" else "Wydatek",
                categoryNames[transaction.categoryId] ?: "Brak kategorii",
                transaction.description,
                Formatters.amountInput(transaction.amount)
            )
            builder.append(row.joinToString(";") { escape(it) }).append("\n")
        }
        return builder.toString()
    }

    fun escape(value: String): String {
        var text = value
        if (text.isNotEmpty() && text[0] in listOf('=', '+', '-', '@')) {
            text = "'$text"
        }
        val needsQuotes = text.contains(';') || text.contains('"') || text.contains('\n')
        if (!needsQuotes) return text
        return "\"" + text.replace("\"", "\"\"") + "\""
    }
}
