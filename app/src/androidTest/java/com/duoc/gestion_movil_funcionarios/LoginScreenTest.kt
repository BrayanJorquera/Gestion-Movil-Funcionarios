package com.duoc.gestion_movil_funcionarios

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.duoc.gestion_movil_funcionarios.ui.screens.LoginScreen
import com.duoc.gestion_movil_funcionarios.viewmodel.LoginViewModel
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_muestraCamposYErroresAlEnviarVacio() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val viewModel = LoginViewModel()
            LoginScreen(navController = navController, viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Correo Electrónico").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar Sesión").assertIsDisplayed()

        composeTestRule.onNodeWithText("Iniciar Sesión").performClick()

        composeTestRule.onNodeWithText("Error: El correo no puede estar vacio").assertIsDisplayed()
        composeTestRule.onNodeWithText("Error: La contraseña no puede estar vacia").assertIsDisplayed()
    }
}