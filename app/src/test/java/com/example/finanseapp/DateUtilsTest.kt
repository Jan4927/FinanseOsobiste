package com.example.finanseapp

import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Test

class DateUtilsTest {

    @Test
    fun formatDate_usesPolishFormat() {
        assertEquals("05.11.2026", DateUtils.formatDate(DateUtils.millisOf(2026, 11, 5)))
    }

    @Test
    fun monthKey_returnsYearAndMonth() {
        assertEquals("2026-11", DateUtils.monthKey(DateUtils.millisOf(2026, 11, 30)))
        assertEquals("2026-01", DateUtils.monthKey(DateUtils.millisOf(2026, 1, 1)))
    }

    @Test
    fun previousAndNextMonth_crossYearBoundary() {
        assertEquals("2025-12", DateUtils.previousMonth("2026-01"))
        assertEquals("2027-01", DateUtils.nextMonth("2026-12"))
        assertEquals("2026-10", DateUtils.previousMonth("2026-11"))
    }

    @Test
    fun monthLabel_usesPolishNames() {
        assertEquals("listopad 2026", DateUtils.monthLabel("2026-11"))
        assertEquals("sty", DateUtils.shortMonthLabel("2026-01"))
    }

    @Test
    fun lastMonths_returnsAscendingList() {
        assertEquals(
            listOf("2025-11", "2025-12", "2026-01"),
            DateUtils.lastMonths(3, "2026-01")
        )
    }

    @Test
    fun money_formatsWithCommaAndCurrency() {
        assertEquals("12,50 zł", Formatters.money(12.5))
        assertEquals("0,00 zł", Formatters.money(0.0))
        assertEquals("12,50", Formatters.amountInput(12.5))
    }
}
