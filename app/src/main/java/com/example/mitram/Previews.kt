package com.example.mitram

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mitram.ui.theme.MitramTheme

// =================== Previews ===================

@Preview(showBackground = true, name = "Auth Screen Preview (Login Mode)")
@Composable
fun AuthScreenPreview() {
    MitramTheme {
        // Corrected: The AuthScreen only requires onLoginSuccess.
        AuthScreen(onLoginSuccess = {})
    }
}

@Preview(showBackground = true, name = "Login Screen Preview")
@Composable
fun LoginScreenPreview() {
    MitramTheme {
        // This preview is correct as it matches the LoginScreen composable's parameters.
        LoginScreen(onLoginSuccess = {}, onBack = {}, onRegisterClick = {}, onForgotPasswordClick = {})
    }
}

@Preview(showBackground = true, name = "Registration Screen Preview")
@Composable
fun RegistrationScreenPreview() {
    MitramTheme {
        // This preview is also correct.
        RegistrationScreen(onRegistrationSuccess = {}, onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MitramTheme {
        ThoughtOfTheDayDialog(
            message = "The only way to do great work is to love what you do.",
            onDismiss = {}
        )
    }
}
