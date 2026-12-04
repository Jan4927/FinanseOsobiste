package com.example.finanseapp.data.local

import com.example.finanseapp.util.DateUtils
import java.time.LocalDate
import java.time.YearMonth

object SampleData {

    private data class Row(
        val monthsAgo: Int,
        val day: Int,
        val type: TransactionType,
        val amount: Double,
        val category: String,
        val description: String
    )

    private val rows = listOf(
        Row(0, 2, TransactionType.INCOME, 4200.0, "Wynagrodzenie", "Wypłata"),
        Row(0, 5, TransactionType.INCOME, 1000.0, "Stypendium", "Stypendium naukowe"),
        Row(0, 3, TransactionType.EXPENSE, 1500.0, "Mieszkanie", "Czynsz"),
        Row(0, 10, TransactionType.EXPENSE, 220.0, "Mieszkanie", "Prąd i internet"),
        Row(0, 4, TransactionType.EXPENSE, 186.40, "Jedzenie", "Zakupy Biedronka"),
        Row(0, 12, TransactionType.EXPENSE, 95.90, "Jedzenie", "Zakupy Lidl"),
        Row(0, 15, TransactionType.EXPENSE, 62.0, "Jedzenie", "Pizza"),
        Row(0, 2, TransactionType.EXPENSE, 119.0, "Transport", "Bilet miesięczny"),
        Row(0, 8, TransactionType.EXPENSE, 48.0, "Rozrywka", "Kino"),
        Row(0, 14, TransactionType.EXPENSE, 29.99, "Rozrywka", "Spotify"),
        Row(0, 11, TransactionType.EXPENSE, 74.50, "Zdrowie", "Apteka"),
        Row(0, 17, TransactionType.EXPENSE, 259.0, "Zakupy", "Buty"),
        Row(1, 1, TransactionType.INCOME, 4200.0, "Wynagrodzenie", "Wypłata"),
        Row(1, 3, TransactionType.EXPENSE, 1500.0, "Mieszkanie", "Czynsz"),
        Row(1, 12, TransactionType.EXPENSE, 410.0, "Jedzenie", "Zakupy spożywcze"),
        Row(1, 2, TransactionType.EXPENSE, 119.0, "Transport", "Bilet miesięczny")
    )

    private val budgetRows = listOf(
        "Jedzenie" to 300.0,
        "Rozrywka" to 150.0,
        "Transport" to 200.0
    )

    fun transactions(categories: List<Category>, today: LocalDate = LocalDate.now()): List<Transaction> {
        val categoryIds = categories.associate { it.name to it.id }
        return rows.mapNotNull { row ->
            val categoryId = categoryIds[row.category] ?: return@mapNotNull null
            val month = YearMonth.from(today).minusMonths(row.monthsAgo.toLong())
            val day = if (row.monthsAgo == 0) minOf(row.day, today.dayOfMonth) else row.day
            Transaction(
                amount = row.amount,
                type = row.type,
                categoryId = categoryId,
                description = row.description,
                date = DateUtils.millisOf(month.year, month.monthValue, day)
            )
        }
    }

    fun budgets(categories: List<Category>, today: LocalDate = LocalDate.now()): List<Budget> {
        val categoryIds = categories.associate { it.name to it.id }
        val month = YearMonth.from(today).toString()
        return budgetRows.mapNotNull { (name, limit) ->
            val categoryId = categoryIds[name] ?: return@mapNotNull null
            Budget(categoryId = categoryId, month = month, limitAmount = limit)
        }
    }
}
