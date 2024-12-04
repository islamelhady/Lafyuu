package com.elhady.lafyuu.feature.auth.presentation.reset_password

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.auth.domain.usecase.ResetPasswordUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateConfirmPassword
import com.elhady.lafyuu.feature.auth.domain.validator.ValidatePassword
import com.elhady.lafyuu.feature.auth.presentation.navigation.EMAIL_ARG
import com.elhady.lafyuu.feature.auth.presentation.navigation.OTP_ARG
import com.elhady.lafyuu.feature.auth.presentation.util.SnackbarEmitter
import com.elhady.lafyuu.feature.auth.presentation.util.SnackbarMessage
import com.elhady.lafyuu.feature.auth.presentation.util.toErrorTextOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val validatePassword: ValidatePassword,
    private val validateConfirmPassword: ValidateConfirmPassword,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val email: String = checkNotNull(savedStateHandle.get<String>(EMAIL_ARG))
    private val otp: String = checkNotNull(savedStateHandle.get<String>(OTP_ARG))

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    private val snackbar = SnackbarEmitter()
    val snackbarMessages = snackbar.messages

    fun onIntent(intent: ResetPasswordUiIntent) {
        when (intent) {
            is ResetPasswordUiIntent.NewPasswordChanged ->
                _uiState.update { it.copy(newPassword = intent.password, newPasswordError = null) }

            is ResetPasswordUiIntent.ConfirmPasswordChanged ->
                _uiState.update {
                    it.copy(
                        confirmPassword = intent.password,
                        confirmPasswordError = null
                    )
                }

            ResetPasswordUiIntent.ResetClicked -> reset()
            ResetPasswordUiIntent.NavigationHandled -> _uiState.update { it.copy(isPasswordReset = false) }
        }
    }

    private fun reset() {
        val state = _uiState.value
        if (state.isLoading) return

        val passwordError = validatePassword(state.newPassword).toErrorTextOrNull()
        val confirmError =
            validateConfirmPassword(state.newPassword, state.confirmPassword).toErrorTextOrNull()
        if (passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    newPasswordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = resetPasswordUseCase(email, otp, state.newPassword)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isPasswordReset = true
                    )
                }

                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    snackbar.emit(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }
}
