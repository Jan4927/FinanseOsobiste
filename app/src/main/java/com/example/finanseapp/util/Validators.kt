package com.example.finanseapp.util

object Validators {

    const val MAX_AMOUNT = 1_000_000_000.0
    const val MAX_DESCRIPTION_LENGTH = 100
    const val MAX_CATEGORY_NAME_LENGTH = 30
    const val MIN_PASSWORD_LENGTH = 6

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun parseAmount(text: String): Double? {
        val cleaned = text.trim().replace(" ", "").replace(',', '.')
        val amount = cleaned.toDoubleOrNull() ?: return null
        if (amount.isNaN() || amount.isInfinite()) return null
        return Math.round(amount * 100) / 100.0
    }

    fun validateAmount(text: String): String? {
        if (text.isBlank()) return "Podaj kwotę"
        val amount = parseAmount(text) ?: return "Kwota musi być liczbą"
        if (amount <= 0) return "Kwota musi być większa od zera"
        if (amount > MAX_AMOUNT) return "Kwota jest za duża"
        return null
    }

    fun validateCategory(categoryId: Long?): String? {
        return if (categoryId == null) "Wybierz kategorię" else null
    }

    fun validateDescription(text: String): String? {
        return if (text.length > MAX_DESCRIPTION_LENGTH) {
            "Opis może mieć maksymalnie $MAX_DESCRIPTION_LENGTH znaków"
        } else null
    }

    fun validateCategoryName(name: String): String? {
        if (name.isBlank()) return "Podaj nazwę kategorii"
        if (name.trim().length > MAX_CATEGORY_NAME_LENGTH) {
            return "Nazwa może mieć maksymalnie $MAX_CATEGORY_NAME_LENGTH znaków"
        }
        return null
    }

    fun validateEmail(email: String): String? {
        if (email.isBlank()) return "Podaj adres e-mail"
        if (!emailRegex.matches(email.trim())) return "Podaj poprawny adres e-mail"
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isEmpty()) return "Podaj hasło"
        if (password.length < MIN_PASSWORD_LENGTH) {
            return "Hasło musi mieć co najmniej $MIN_PASSWORD_LENGTH znaków"
        }
        return null
    }
}
