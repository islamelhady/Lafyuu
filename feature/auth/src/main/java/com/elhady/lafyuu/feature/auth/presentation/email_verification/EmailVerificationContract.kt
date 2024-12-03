package com.elhady.lafyuu.feature.auth.presentation.email_verification

import com.elhady.lafyuu.core.ui.text.UiText

data class EmailVerificationUiState(
    val email: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val timerSeconds: Int = RESEND_COOLDOWN_SECONDS,
    val otpError: UiText? = null,
    val isVerified: Boolean = false
) {
    val isResendEnabled: Boolean get() = timerSeconds == 0
}

const val RESEND_COOLDOWN_SECONDS = 45

sealed interface EmailVerificationUiIntent {
    data class OtpChanged(val otp: String) : EmailVerificationUiIntent
    data object VerifyClicked : EmailVerificationUiIntent
    data object ResendOtpClicked : EmailVerificationUiIntent
    data object NavigationHandled : EmailVerificationUiIntent
}
