package com.example.finanseapp

import com.example.finanseapp.util.TransactionSort
import com.example.finanseapp.util.TransactionSorter
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionSorterTest {

    private val transactions = TestData.transactions

    @Test
    fun dateDesc_newestFirst() {
        val result = TransactionSorter.sort(transactions, TransactionSort.DATE_DESC)
        assertEquals(listOf(4L, 3L, 2L, 1L, 5L), result.map { it.id })
    }

    @Test
    fun amountDesc_biggestFirst() {
        val result = TransactionSorter.sort(transactions, TransactionSort.AMOUNT_DESC)
        assertEquals(3000.0, result.first().amount, 0.001)
        assertEquals(50.0, result.last().amount, 0.001)
    }

    @Test
    fun amountAsc_smallestFirst() {
        val result = TransactionSorter.sort(transactions, TransactionSort.AMOUNT_ASC)
        assertEquals(50.0, result.first().amount, 0.001)
        assertEquals(3000.0, result.last().amount, 0.001)
    }

    @Test
    fun emptyList_staysEmpty() {
        assertEquals(0, TransactionSorter.sort(emptyList(), TransactionSort.AMOUNT_ASC).size)
    }
}
