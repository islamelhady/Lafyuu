package com.elhady.lafyuu.feature.auth.presentation.otp

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.auth.R
import com.elhady.lafyuu.feature.auth.domain.usecase.ResendOtpUseCase
import com.elhady.lafyuu.feature.auth.domain.usecase.ValidateOtpUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateOtp
import com.elhady.lafyuu.feature.auth.presentation.navigation.EMAIL_ARG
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
class OtpViewModel @Inject constructor(
    private val validateOtpUseCase: ValidateOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase,
    private val validateOtp: ValidateOtp,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val email: String = checkNotNull(savedStateHandle.get<String>(EMAIL_ARG))

    private val _uiState = MutableStateFlow(OtpUiState(email = email))
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private val snackbar = SnackbarEmitter()
    val snackbarMessages = snackbar.messages

    fun onIntent(intent: OtpUiIntent) {
        when (intent) {
            is OtpUiIntent.OtpChanged -> _uiState.update {
                it.copy(otp = intent.otp.filter(Char::isDigit).take(ValidateOtp.OTP_LENGTH), otpError = null)
            }
            OtpUiIntent.VerifyClicked -> verify()
            OtpUiIntent.ResendOtpClicked -> resend()
            OtpUiIntent.NavigationHandled -> _uiState.update { it.copy(isVerified = false) }
        }
    }

    private fun verify() {
        val state = _uiState.value
        if (state.isLoading) return

        val otpError = validateOtp(state.otp).toErrorTextOrNull()
        if (otpError != null) {
            _uiState.update { it.copy(otpError = otpError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = validateOtpUseCase(email, state.otp)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, isVerified = true) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    snackbar.emit(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }

    private fun resend() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = resendOtpUseCase(email)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    snackbar.emit(
                        SnackbarMessage(UiText.Resource(R.string.otp_resent_successfully), AlertType.Success)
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