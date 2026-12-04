package com.example.finanseapp

import com.example.finanseapp.util.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun parseAmount_acceptsCommaAndDot() {
        assertEquals(12.5, Validators.parseAmount("12,50")!!, 0.001)
        assertEquals(12.5, Validators.parseAmount("12.5")!!, 0.001)
        assertEquals(1200.5, Validators.parseAmount(" 1 200,5 ")!!, 0.001)
    }

    @Test
    fun parseAmount_roundsToTwoDecimals() {
        assertEquals(10.13, Validators.parseAmount("10,126")!!, 0.0001)
    }

    @Test
    fun parseAmount_returnsNullForText() {
        assertNull(Validators.parseAmount("abc"))
        assertNull(Validators.parseAmount("NaN"))
    }

    @Test
    fun validateAmount_emptyText() {
        assertEquals("Podaj kwotę", Validators.validateAmount(""))
        assertEquals("Podaj kwotę", Validators.validateAmount("   "))
    }

    @Test
    fun validateAmount_notANumber() {
        assertEquals("Kwota musi być liczbą", Validators.validateAmount("abc"))
    }

    @Test
    fun validateAmount_zeroAndNegative() {
        assertEquals("Kwota musi być większa od zera", Validators.validateAmount("0"))
        assertEquals("Kwota musi być większa od zera", Validators.validateAmount("-5"))
    }

    @Test
    fun validateAmount_tooLarge() {
        assertEquals("Kwota jest za duża", Validators.validateAmount("2000000000"))
    }

    @Test
    fun validateAmount_correctValue() {
        assertNull(Validators.validateAmount("12,50"))
        assertNull(Validators.validateAmount("100"))
    }

    @Test
    fun validateCategory_requiresSelection() {
        assertEquals("Wybierz kategorię", Validators.validateCategory(null))
        assertNull(Validators.validateCategory(1L))
    }

    @Test
    fun validateDescription_limitsLength() {
        assertNull(Validators.validateDescription(""))
        assertNull(Validators.validateDescription("a".repeat(100)))
        assertNotNull(Validators.validateDescription("a".repeat(101)))
    }

    @Test
    fun validateCategoryName_blankAndTooLong() {
        assertEquals("Podaj nazwę kategorii", Validators.validateCategoryName("  "))
        assertNotNull(Validators.validateCategoryName("a".repeat(31)))
        assertNull(Validators.validateCategoryName("Jedzenie"))
    }

    @Test
    fun validateEmail_checksFormat() {
        assertEquals("Podaj adres e-mail", Validators.validateEmail(""))
        assertEquals("Podaj poprawny adres e-mail", Validators.validateEmail("jan@"))
        assertEquals("Podaj poprawny adres e-mail", Validators.validateEmail("jan.example.com"))
        assertNull(Validators.validateEmail("jan.kowalski@example.com"))
    }

    @Test
    fun validatePassword_checksLength() {
        assertEquals("Podaj hasło", Validators.validatePassword(""))
        assertNotNull(Validators.validatePassword("12345"))
        assertNull(Validators.validatePassword("123456"))
    }
}
