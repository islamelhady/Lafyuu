package com.elhady.lafyuu.feature.profile.presentation

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.profile.presentation.model.UserUiModel

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: UserUiModel? = null,
    val error: UiText? = null,
    val showLogoutConfirmation: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isLoggedOut: Boolean = false,
    val showPasswordChangedMessage: Boolean = false
)

sealed interface ProfileUiIntent {
    data object RetryClicked : ProfileUiIntent
    data object ChangePasswordClicked : ProfileUiIntent
    data object BackClicked : ProfileUiIntent
    data object LogoutClicked : ProfileUiIntent
    data object LogoutConfirmed : ProfileUiIntent
    data object LogoutDismissed : ProfileUiIntent
    data object PasswordChangedMessageShown : ProfileUiIntent
    data object NavigationHandled : ProfileUiIntent
}

sealed interface ProfileUiEffect {
    data object NavigateToChangePassword : ProfileUiEffect
    data object NavigateBack : ProfileUiEffect
    data class ShowSnackbar(val message: UiText, val type: AlertType = AlertType.Error) : ProfileUiEffect
}