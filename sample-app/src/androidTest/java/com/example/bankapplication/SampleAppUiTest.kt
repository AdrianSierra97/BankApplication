package com.example.bankapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bankapplication.sdk.core.session.SessionManager
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SampleAppUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        SessionManager.getInstance().clearSession()
    }

    @Test
    fun launchApp_showsLoginScreenElements() {
        composeTestRule.onNodeWithText("Banca Móvil - Autenticación").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Campo de entrada de usuario").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Campo de entrada de contraseña").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Botón de inicio de sesión").assertIsDisplayed()
    }

    @Test
    fun loginWithInvalidCredentials_displaysError() {
        composeTestRule.onNodeWithContentDescription("Campo de entrada de usuario")
            .performTextInput("user123")
        composeTestRule.onNodeWithContentDescription("Campo de entrada de contraseña")
            .performTextInput("WrongPass")

        composeTestRule.onNodeWithContentDescription("Botón de inicio de sesión")
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Credenciales incorrectas. Intentos restantes: 4")
            .assertIsDisplayed()
    }

    @Test
    fun loginWithValidCredentials_navigatesToAccountScreen() {
        composeTestRule.onNodeWithContentDescription("Campo de entrada de usuario")
            .performTextInput("user123")
        composeTestRule.onNodeWithContentDescription("Campo de entrada de contraseña")
            .performTextInput("SecurePass123!")

        composeTestRule.onNodeWithContentDescription("Botón de inicio de sesión")
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Mi Cuenta Bancaria").assertIsDisplayed()
        composeTestRule.onNodeWithText("SALDO DISPONIBLE").assertIsDisplayed()
        composeTestRule.onNodeWithText("$15432.50 USD").assertIsDisplayed()
    }
}
