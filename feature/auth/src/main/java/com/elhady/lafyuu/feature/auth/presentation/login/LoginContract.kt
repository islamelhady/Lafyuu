package com.elhady.lafyuu.feature.auth.presentation.login

import com.elhady.lafyuu.core.ui.text.UiText

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val isLoggedIn: Boolean = false
)

sealed interface LoginUiIntent {
    data class EmailChanged(val email: String) : LoginUiIntent
    data class PasswordChanged(val password: String) : LoginUiIntent
    data object LoginClicked : LoginUiIntent
    data class GoogleIdTokenReceived(val idToken: String) : LoginUiIntent
    data class GoogleSignInFailed(val message: UiText) : LoginUiIntent
    data object NavigationHandled : LoginUiIntent
}
