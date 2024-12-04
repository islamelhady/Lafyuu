package com.elhady.lafyuu.feature.auth.presentation.reset_password

import com.elhady.lafyuu.core.ui.text.UiText

data class ResetPasswordUiState(
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val newPasswordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val isPasswordReset: Boolean = false
)

sealed interface ResetPasswordUiIntent {
    data class NewPasswordChanged(val password: String) : ResetPasswordUiIntent
    data class ConfirmPasswordChanged(val password: String) : ResetPasswordUiIntent
    data object ResetClicked : ResetPasswordUiIntent
    data object NavigationHandled : ResetPasswordUiIntent
}
