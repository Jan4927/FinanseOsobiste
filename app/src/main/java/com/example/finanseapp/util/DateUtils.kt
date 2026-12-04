package com.example.finanseapp.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object DateUtils {

    private val dayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    private val monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

    private val monthNames = listOf(
        "styczeń", "luty", "marzec", "kwiecień", "maj", "czerwiec",
        "lipiec", "sierpień", "wrzesień", "październik", "listopad", "grudzień"
    )
    private val shortMonthNames = listOf(
        "sty", "lut", "mar", "kwi", "maj", "cze", "lip", "sie", "wrz", "paź", "lis", "gru"
    )

    fun millisOf(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun todayMillis(): Long {
        return LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    private fun toLocalDate(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    }

    fun formatDate(millis: Long): String = toLocalDate(millis).format(dayFormatter)

    fun formatDateTime(millis: Long): String {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dateTimeFormatter)
    }

    fun monthKey(millis: Long): String = toLocalDate(millis).format(monthFormatter)

    fun currentMonthKey(): String = LocalDate.now().format(monthFormatter)

    fun previousMonth(monthKey: String): String {
        return YearMonth.parse(monthKey).minusMonths(1).format(monthFormatter)
    }

    fun nextMonth(monthKey: String): String {
        return YearMonth.parse(monthKey).plusMonths(1).format(monthFormatter)
    }

    fun monthLabel(monthKey: String): String {
        val yearMonth = YearMonth.parse(monthKey)
        return monthNames[yearMonth.monthValue - 1] + " " + yearMonth.year
    }

    fun shortMonthLabel(monthKey: String): String {
        return shortMonthNames[YearMonth.parse(monthKey).monthValue - 1]
    }

    fun lastMonths(count: Int, endMonthKey: String): List<String> {
        val end = YearMonth.parse(endMonthKey)
        return (count - 1 downTo 0).map { end.minusMonths(it.toLong()).format(monthFormatter) }
    }
}
