package com.example.finanseapp

import com.example.finanseapp.data.local.Budget
import com.example.finanseapp.util.ReportCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportCalculatorTest {

    private val transactions = TestData.transactions
    private val categories = TestData.categories

    @Test
    fun totals_sumIncomeAndExpense() {
        assertEquals(3000.0, ReportCalculator.totalIncome(transactions), 0.001)
        assertEquals(430.0, ReportCalculator.totalExpense(transactions), 0.001)
        assertEquals(2570.0, ReportCalculator.balance(transactions), 0.001)
    }

    @Test
    fun totals_emptyListGivesZero() {
        assertEquals(0.0, ReportCalculator.balance(emptyList()), 0.001)
    }

    @Test
    fun forMonth_returnsOnlyThatMonth() {
        assertEquals(4, ReportCalculator.forMonth(transactions, "2026-11").size)
        assertEquals(1, ReportCalculator.forMonth(transactions, "2026-10").size)
        assertEquals(0, ReportCalculator.forMonth(transactions, "2026-09").size)
    }

    @Test
    fun expensesByCategory_groupsAndSortsDescending() {
        val november = ReportCalculator.forMonth(transactions, "2026-11")
        val result = ReportCalculator.expensesByCategory(november, categories)

        assertEquals(2, result.size)
        assertEquals("Jedzenie", result[0].name)
        assertEquals(300.0, result[0].amount, 0.001)
        assertEquals("Transport", result[1].name)
        assertEquals(50.0, result[1].amount, 0.001)
    }

    @Test
    fun monthlySummaries_returnsOneEntryPerMonth() {
        val result = ReportCalculator.monthlySummaries(transactions, listOf("2026-09", "2026-10", "2026-11"))

        assertEquals(3, result.size)
        assertEquals(0.0, result[0].expense, 0.001)
        assertEquals(80.0, result[1].expense, 0.001)
        assertEquals(3000.0, result[2].income, 0.001)
        assertEquals(350.0, result[2].expense, 0.001)
    }

    @Test
    fun budgetStatuses_calculatesSpentAmount() {
        val budgets = listOf(
            Budget(id = 1, categoryId = TestData.food.id, month = "2026-11", limitAmount = 250.0),
            Budget(id = 2, categoryId = TestData.transport.id, month = "2026-11", limitAmount = 200.0),
            Budget(id = 3, categoryId = TestData.food.id, month = "2026-10", limitAmount = 500.0)
        )

        val result = ReportCalculator.budgetStatuses(budgets, transactions, categories, "2026-11")

        assertEquals(2, result.size)

        val food = result[0]
        assertEquals("Jedzenie", food.categoryName)
        assertEquals(300.0, food.spent, 0.001)
        assertTrue(food.isExceeded)
        assertEquals(-50.0, food.remaining, 0.001)
        assertEquals(1f, food.progress, 0.001f)

        val transport = result[1]
        assertEquals(50.0, transport.spent, 0.001)
        assertFalse(transport.isExceeded)
        assertEquals(150.0, transport.remaining, 0.001)
        assertEquals(0.25f, transport.progress, 0.001f)
    }
}
