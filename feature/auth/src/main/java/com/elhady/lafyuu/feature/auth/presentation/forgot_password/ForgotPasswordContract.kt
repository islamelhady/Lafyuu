package com.elhady.lafyuu.feature.auth.presentation.forgot_password

import com.elhady.lafyuu.core.ui.text.UiText

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val emailError: UiText? = null,
    val otpTargetEmail: String? = null
)

sealed interface ForgotPasswordUiIntent {
    data class EmailChanged(val email: String) : ForgotPasswordUiIntent
    data object SubmitClicked : ForgotPasswordUiIntent
    data object NavigationHandled : ForgotPasswordUiIntent
}
