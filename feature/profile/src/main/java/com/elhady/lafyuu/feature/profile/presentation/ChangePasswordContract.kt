package com.elhady.lafyuu.feature.profile.presentation

import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.ui.text.UiText

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val isLoading: Boolean = false,
    val currentPasswordError: UiText? = null,
    val newPasswordError: UiText? = null,
    val confirmPasswordError: UiText? = null,
    val isPasswordChanged: Boolean = false
)

sealed interface ChangePasswordUiIntent {
    data class CurrentPasswordChanged(val value: String) : ChangePasswordUiIntent
    data class NewPasswordChanged(val value: String) : ChangePasswordUiIntent
    data class ConfirmNewPasswordChanged(val value: String) : ChangePasswordUiIntent
    data object SubmitClicked : ChangePasswordUiIntent
    data object BackClicked : ChangePasswordUiIntent
    data object NavigationHandled : ChangePasswordUiIntent
}

sealed interface ChangePasswordUiEffect {
    data object NavigateBack : ChangePasswordUiEffect
    data class ShowSnackbar(val message: UiText, val type: AlertType = AlertType.Error) : ChangePasswordUiEffect
}