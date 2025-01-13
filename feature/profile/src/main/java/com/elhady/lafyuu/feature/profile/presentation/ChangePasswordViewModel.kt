package com.elhady.lafyuu.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.profile.domain.usecase.ChangePasswordUseCase
import com.elhady.lafyuu.feature.profile.domain.usecase.ValidateChangePassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePassword: ChangePasswordUseCase,
    private val validateChangePassword: ValidateChangePassword
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<ChangePasswordUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<ChangePasswordUiEffect> = _uiEffect.asSharedFlow()

    fun onIntent(intent: ChangePasswordUiIntent) {
        when (intent) {
            is ChangePasswordUiIntent.CurrentPasswordChanged ->
                _uiState.update { it.copy(currentPassword = intent.value, currentPasswordError = null) }
            is ChangePasswordUiIntent.NewPasswordChanged ->
                _uiState.update { it.copy(newPassword = intent.value, newPasswordError = null) }
            is ChangePasswordUiIntent.ConfirmNewPasswordChanged ->
                _uiState.update { it.copy(confirmNewPassword = intent.value, confirmPasswordError = null) }
            ChangePasswordUiIntent.SubmitClicked -> submit()
            ChangePasswordUiIntent.BackClicked -> sendEffect(ChangePasswordUiEffect.NavigateBack)
            ChangePasswordUiIntent.NavigationHandled -> _uiState.update { it.copy(isPasswordChanged = false) }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val validation = validateChangePassword(
            state.currentPassword,
            state.newPassword,
            state.confirmNewPassword
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    currentPasswordError = validation.currentPasswordError?.toErrorText(),
                    newPasswordError = validation.newPasswordError?.toErrorText(),
                    confirmPasswordError = validation.confirmPasswordError?.toErrorText()
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = changePassword(state.currentPassword, state.newPassword, state.confirmNewPassword)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, isPasswordChanged = true) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.emit(ChangePasswordUiEffect.ShowSnackbar(result.error.toUiText()))
                }
            }
        }
    }

    private fun sendEffect(effect: ChangePasswordUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}