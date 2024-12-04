package com.elhady.lafyuu.feature.auth.presentation.register

import com.elhady.lafyuu.core.ui.text.UiText

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val firstNameError: UiText? = null,
    val lastNameError: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val verificationEmail: String? = null
)

sealed interface RegisterUiIntent {
    data class FirstNameChanged(val name: String) : RegisterUiIntent
    data class LastNameChanged(val name: String) : RegisterUiIntent
    data class EmailChanged(val email: String) : RegisterUiIntent
    data class PasswordChanged(val password: String) : RegisterUiIntent
    data class ConfirmPasswordChanged(val password: String) : RegisterUiIntent
    data object RegisterClicked : RegisterUiIntent
    data object NavigationHandled : RegisterUiIntent
}
