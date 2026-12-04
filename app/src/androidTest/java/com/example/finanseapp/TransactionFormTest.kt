package com.example.finanseapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.finanseapp.data.local.Category
import com.example.finanseapp.data.local.TransactionType
import com.example.finanseapp.ui.screens.TransactionForm
import com.example.finanseapp.ui.theme.FinanseAppTheme
import com.example.finanseapp.viewmodel.TransactionFormData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TransactionFormTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val categories = listOf(
        Category(id = 1, name = "Jedzenie", type = TransactionType.EXPENSE, color = 0xFFE53935),
        Category(id = 2, name = "Wynagrodzenie", type = TransactionType.INCOME, color = 0xFF43A047)
    )

    private var saved: TransactionFormData? = null

    private fun showForm() {
        saved = null
        composeRule.setContent {
            FinanseAppTheme(darkTheme = false) {
                TransactionForm(
                    categories = categories,
                    initial = null,
                    onSave = { saved = it }
                )
            }
        }
    }

    @Test
    fun emptyForm_showsErrorsAndDoesNotSave() {
        showForm()

        composeRule.onNodeWithTag("saveButton").performScrollTo().performClick()

        composeRule.onNodeWithText("Podaj kwotę").assertIsDisplayed()
        composeRule.onNodeWithText("Wybierz kategorię").assertIsDisplayed()
        assertNull(saved)
    }

    @Test
    fun wrongAmount_showsError() {
        showForm()

        composeRule.onNodeWithTag("amountField").performTextInput("abc")
        composeRule.onNodeWithText("Jedzenie").performClick()
        composeRule.onNodeWithTag("saveButton").performScrollTo().performClick()

        composeRule.onNodeWithText("Kwota musi być liczbą").assertIsDisplayed()
        assertNull(saved)
    }

    @Test
    fun correctData_callsOnSave() {
        showForm()

        composeRule.onNodeWithTag("amountField").performTextInput("25,50")
        composeRule.onNodeWithText("Jedzenie").performClick()
        composeRule.onNodeWithTag("descriptionField").performTextInput("Obiad")
        composeRule.onNodeWithTag("saveButton").performScrollTo().performClick()

        assertNotNull(saved)
        assertEquals(25.5, saved!!.amount, 0.001)
        assertEquals(1L, saved!!.categoryId)
        assertEquals("Obiad", saved!!.description)
        assertEquals(TransactionType.EXPENSE, saved!!.type)
    }

    @Test
    fun changingType_showsOtherCategories() {
        showForm()

        composeRule.onNodeWithText("Przychód").performClick()

        composeRule.onNodeWithText("Wynagrodzenie").assertIsDisplayed()
        composeRule.onNodeWithText("Jedzenie").assertDoesNotExist()
    }
}
