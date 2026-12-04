package com.example.finanseapp.data.local

val categoryColors: List<Long> = listOf(
    0xFFE53935,
    0xFFFB8C00,
    0xFFFDD835,
    0xFF43A047,
    0xFF00897B,
    0xFF1E88E5,
    0xFF5E35B1,
    0xFFD81B60,
    0xFF6D4C41,
    0xFF757575
)

val defaultCategories: List<Category> = listOf(
    Category(name = "Jedzenie", type = TransactionType.EXPENSE, color = 0xFFE53935),
    Category(name = "Transport", type = TransactionType.EXPENSE, color = 0xFF1E88E5),
    Category(name = "Mieszkanie", type = TransactionType.EXPENSE, color = 0xFF6D4C41),
    Category(name = "Rozrywka", type = TransactionType.EXPENSE, color = 0xFF5E35B1),
    Category(name = "Zdrowie", type = TransactionType.EXPENSE, color = 0xFF00897B),
    Category(name = "Zakupy", type = TransactionType.EXPENSE, color = 0xFFFB8C00),
    Category(name = "Inne wydatki", type = TransactionType.EXPENSE, color = 0xFF757575),
    Category(name = "Wynagrodzenie", type = TransactionType.INCOME, color = 0xFF43A047),
    Category(name = "Stypendium", type = TransactionType.INCOME, color = 0xFFFDD835),
    Category(name = "Inne przychody", type = TransactionType.INCOME, color = 0xFFD81B60)
)
