package com.elhady.lafyuu.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.auth.domain.usecase.GoogleLoginUseCase
import com.elhady.lafyuu.feature.auth.domain.usecase.LoginUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateEmail
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateLoginPassword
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
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val googleLoginUseCase: GoogleLoginUseCase,
    private val validateEmail: ValidateEmail,
    private val validateLoginPassword: ValidateLoginPassword
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val snackbar = SnackbarEmitter()
    val snackbarMessages = snackbar.messages

    fun onIntent(intent: LoginUiIntent) {
        when (intent) {
            is LoginUiIntent.EmailChanged ->
                _uiState.update { it.copy(email = intent.email, emailError = null) }
            is LoginUiIntent.PasswordChanged ->
                _uiState.update { it.copy(password = intent.password, passwordError = null) }
            LoginUiIntent.LoginClicked -> login()
            is LoginUiIntent.GoogleIdTokenReceived ->
                authenticate { googleLoginUseCase(intent.idToken) }
            is LoginUiIntent.GoogleSignInFailed -> showError(intent.message)
            LoginUiIntent.NavigationHandled -> _uiState.update { it.copy(isLoggedIn = false) }
        }
    }

    private fun login() {
        val state = _uiState.value
        if (state.isLoading) return

        val email = state.email.trim()
        val emailError = validateEmail(email).toErrorTextOrNull()
        val passwordError = validateLoginPassword(state.password).toErrorTextOrNull()
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        authenticate { loginUseCase(email, state.password) }
    }

    private fun authenticate(request: suspend () -> AppResult<Unit>) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = request()) {
                is AppResult.Success ->
                    _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    showError(result.error.toUiText())
                }
            }
        }
    }

    private fun showError(message: UiText) {
        viewModelScope.launch { snackbar.emit(SnackbarMessage(message)) }
    }
}
