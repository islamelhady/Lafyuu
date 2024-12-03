package com.elhady.lafyuu.feature.auth.presentation.forgot_password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.auth.domain.usecase.ForgotPasswordUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateEmail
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
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val validateEmail: ValidateEmail
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val snackbar = SnackbarEmitter()
    val snackbarMessages = snackbar.messages

    fun onIntent(intent: ForgotPasswordUiIntent) {
        when (intent) {
            is ForgotPasswordUiIntent.EmailChanged ->
                _uiState.update { it.copy(email = intent.email, emailError = null) }
            ForgotPasswordUiIntent.SubmitClicked -> submit()
            ForgotPasswordUiIntent.NavigationHandled -> _uiState.update { it.copy(otpTargetEmail = null) }
        }
    }

    private fun submit() {
        if (_uiState.value.isLoading) return

        val email = _uiState.value.email.trim()
        val emailError = validateEmail(email).toErrorTextOrNull()
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = forgotPasswordUseCase(email)) {
                is AppResult.Success ->
                    _uiState.update { it.copy(isLoading = false, otpTargetEmail = email) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    snackbar.emit(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }
}