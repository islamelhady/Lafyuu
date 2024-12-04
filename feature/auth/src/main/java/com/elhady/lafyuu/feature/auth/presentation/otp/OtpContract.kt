package com.elhady.lafyuu.feature.auth.presentation.otp

import com.elhady.lafyuu.core.ui.text.UiText

data class OtpUiState(
    val email: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val otpError: UiText? = null,
    val isVerified: Boolean = false
)

sealed interface OtpUiIntent {
    data class OtpChanged(val otp: String) : OtpUiIntent
    data object VerifyClicked : OtpUiIntent
    data object ResendOtpClicked : OtpUiIntent
    data object NavigationHandled : OtpUiIntent
}
