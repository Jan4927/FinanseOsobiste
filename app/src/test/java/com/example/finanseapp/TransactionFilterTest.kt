package com.example.finanseapp

import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.util.TransactionFilter
import com.example.finanseapp.util.TransactionFilters
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionFilterTest {

    private val transactions = TestData.transactions
    private val categories = TestData.categories

    private fun filter(filter: TransactionFilter) =
        TransactionFilters.apply(transactions, filter, categories)

    @Test
    fun emptyFilter_returnsEverything() {
        assertEquals(5, filter(TransactionFilter()).size)
    }

    @Test
    fun query_matchesDescriptionIgnoringCase() {
        val result = filter(TransactionFilter(query = "OBIAD"))
        assertEquals(1, result.size)
        assertEquals(3L, result[0].id)
    }

    @Test
    fun query_matchesCategoryName() {
        assertEquals(2, filter(TransactionFilter(query = "transport")).size)
    }

    @Test
    fun type_filtersIncomeAndExpense() {
        assertEquals(1, filter(TransactionFilter(type = TransactionType.INCOME)).size)
        assertEquals(4, filter(TransactionFilter(type = TransactionType.EXPENSE)).size)
    }

    @Test
    fun category_filtersBySelectedCategory() {
        assertEquals(2, filter(TransactionFilter(categoryId = TestData.food.id)).size)
    }

    @Test
    fun month_filtersBySelectedMonth() {
        assertEquals(1, filter(TransactionFilter(month = "2026-10")).size)
    }

    @Test
    fun combinedFilters_mustAllMatch() {
        val result = filter(
            TransactionFilter(
                type = TransactionType.EXPENSE,
                categoryId = TestData.transport.id,
                month = "2026-11"
            )
        )
        assertEquals(1, result.size)
        assertEquals("Bilet miesięczny", result[0].description)
    }

    @Test
    fun noMatches_returnsEmptyList() {
        assertEquals(0, filter(TransactionFilter(query = "nie ma takiego")).size)
    }
}
