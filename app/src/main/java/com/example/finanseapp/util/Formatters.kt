package com.example.finanseapp.util

import java.util.Locale

object Formatters {

    private val polish: Locale = Locale.forLanguageTag("pl-PL")

    fun money(amount: Double): String = String.format(polish, "%.2f zł", amount)

    fun amountInput(amount: Double): String = String.format(polish, "%.2f", amount)
}
