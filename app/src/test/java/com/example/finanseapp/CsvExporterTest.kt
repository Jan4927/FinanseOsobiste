package com.example.finanseapp

import com.example.finanseapp.data.local.Transaction
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.util.CsvExporter
import com.example.finanseapp.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvExporterTest {

    @Test
    fun buildCsv_startsWithHeader() {
        val lines = CsvExporter.buildCsv(emptyList(), TestData.categories).trim().split("\n")
        assertEquals(1, lines.size)
        assertEquals("Data;Typ;Kategoria;Opis;Kwota", lines[0])
    }

    @Test
    fun buildCsv_writesOneLinePerTransaction() {
        val lines = CsvExporter.buildCsv(TestData.transactions, TestData.categories).trim().split("\n")

        assertEquals(6, lines.size)
        assertEquals("01.11.2026;Przychód;Wynagrodzenie;Wypłata;3000,00", lines[1])
        assertEquals("10.11.2026;Wydatek;Jedzenie;Obiad;100,00", lines[3])
    }

    @Test
    fun buildCsv_unknownCategory() {
        val transaction = Transaction(9, 10.0, TransactionType.EXPENSE, 99, "Test", DateUtils.millisOf(2026, 1, 2))
        val lines = CsvExporter.buildCsv(listOf(transaction), TestData.categories).trim().split("\n")
        assertEquals("02.01.2026;Wydatek;Brak kategorii;Test;10,00", lines[1])
    }

    @Test
    fun escape_plainTextIsNotChanged() {
        assertEquals("Obiad", CsvExporter.escape("Obiad"))
    }

    @Test
    fun escape_semicolonAndQuotes() {
        assertEquals("\"a;b\"", CsvExporter.escape("a;b"))
        assertEquals("\"Film \"\"Diuna\"\"\"", CsvExporter.escape("Film \"Diuna\""))
    }

    @Test
    fun escape_blocksSpreadsheetFormulas() {
        assertEquals("'=1+1", CsvExporter.escape("=1+1"))
    }
}
