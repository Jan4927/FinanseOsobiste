package com.example.finanseapp

import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.util.DateUtils

object TestData {

    val food = Category(id = 1, name = "Jedzenie", type = TransactionType.EXPENSE, color = 0xFFE53935)
    val transport = Category(id = 2, name = "Transport", type = TransactionType.EXPENSE, color = 0xFF1E88E5)
    val salary = Category(id = 3, name = "Wynagrodzenie", type = TransactionType.INCOME, color = 0xFF43A047)

    val categories = listOf(food, transport, salary)

    val transactions = listOf(
        Transaction(1, 3000.0, TransactionType.INCOME, salary.id, "Wypłata", DateUtils.millisOf(2026, 11, 1)),
        Transaction(2, 200.0, TransactionType.EXPENSE, food.id, "Zakupy w sklepie", DateUtils.millisOf(2026, 11, 3)),
        Transaction(3, 100.0, TransactionType.EXPENSE, food.id, "Obiad", DateUtils.millisOf(2026, 11, 10)),
        Transaction(4, 50.0, TransactionType.EXPENSE, transport.id, "Bilet miesięczny", DateUtils.millisOf(2026, 11, 12)),
        Transaction(5, 80.0, TransactionType.EXPENSE, transport.id, "Paliwo", DateUtils.millisOf(2026, 10, 20))
    )
}
