package com.example.finanseapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.finanseapp.ui.screens.LoginContent
import com.example.finanseapp.ui.theme.FinanseAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var loggedEmail: String? = null

    private fun showLogin(error: String? = null) {
        loggedEmail = null
        composeRule.setContent {
            FinanseAppTheme(darkTheme = false) {
                LoginContent(
                    isLoading = false,
                    error = error,
                    onLogin = { email, _ -> loggedEmail = email },
                    onRegister = { _, _ -> }
                )
            }
        }
    }

    @Test
    fun wrongEmail_showsError() {
        showLogin()

        composeRule.onNodeWithTag("emailField").performTextInput("jan@")
        composeRule.onNodeWithTag("passwordField").performTextInput("haslo123")
        composeRule.onNodeWithTag("submitButton").performClick()

        composeRule.onNodeWithText("Podaj poprawny adres e-mail").assertIsDisplayed()
        assertNull(loggedEmail)
    }

    @Test
    fun shortPassword_showsError() {
        showLogin()

        composeRule.onNodeWithTag("emailField").performTextInput("jan@example.com")
        composeRule.onNodeWithTag("passwordField").performTextInput("123")
        composeRule.onNodeWithTag("submitButton").performClick()

        composeRule.onNodeWithText("Hasło musi mieć co najmniej 6 znaków").assertIsDisplayed()
        assertNull(loggedEmail)
    }

    @Test
    fun correctData_callsOnLogin() {
        showLogin()

        composeRule.onNodeWithTag("emailField").performTextInput("jan@example.com")
        composeRule.onNodeWithTag("passwordField").performTextInput("haslo123")
        composeRule.onNodeWithTag("submitButton").performClick()

        assertEquals("jan@example.com", loggedEmail)
    }

    @Test
    fun serverError_isDisplayed() {
        showLogin(error = "Nieprawidłowy e-mail lub hasło")

        composeRule.onNodeWithText("Nieprawidłowy e-mail lub hasło").assertIsDisplayed()
    }
}
