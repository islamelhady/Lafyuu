package com.elhady.lafyuu.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.auth.domain.usecase.RegisterUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateConfirmPassword
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateEmail
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateName
import com.elhady.lafyuu.feature.auth.domain.validator.ValidatePassword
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
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val validateName: ValidateName,
    private val validateEmail: ValidateEmail,
    private val validatePassword: ValidatePassword,
    private val validateConfirmPassword: ValidateConfirmPassword
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val snackbar = SnackbarEmitter()
    val snackbarMessages = snackbar.messages

    fun onIntent(intent: RegisterUiIntent) {
        when (intent) {
            is RegisterUiIntent.FirstNameChanged ->
                _uiState.update { it.copy(firstName = intent.name, firstNameError = null) }
            is RegisterUiIntent.LastNameChanged ->
                _uiState.update { it.copy(lastName = intent.name, lastNameError = null) }
            is RegisterUiIntent.EmailChanged ->
                _uiState.update { it.copy(email = intent.email, emailError = null) }
            is RegisterUiIntent.PasswordChanged ->
                _uiState.update { it.copy(password = intent.password, passwordError = null) }
            is RegisterUiIntent.ConfirmPasswordChanged ->
                _uiState.update { it.copy(confirmPassword = intent.password, confirmPasswordError = null) }
            RegisterUiIntent.RegisterClicked -> register()
            RegisterUiIntent.NavigationHandled -> _uiState.update { it.copy(verificationEmail = null) }
        }
    }

    private fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val firstName = state.firstName.trim()
        val lastName = state.lastName.trim()
        val email = state.email.trim()

        val firstNameError = validateName(firstName).toErrorTextOrNull()
        val lastNameError = validateName(lastName).toErrorTextOrNull()
        val emailError = validateEmail(email).toErrorTextOrNull()
        val passwordError = validatePassword(state.password).toErrorTextOrNull()
        val confirmError = validateConfirmPassword(state.password, state.confirmPassword).toErrorTextOrNull()

        if (listOf(firstNameError, lastNameError, emailError, passwordError, confirmError).any { it != null }) {
            _uiState.update {
                it.copy(
                    firstNameError = firstNameError,
                    lastNameError = lastNameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = registerUseCase(email, state.password, firstName, lastName)) {
                is AppResult.Success ->
                    _uiState.update { it.copy(isLoading = false, verificationEmail = email) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    snackbar.emit(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }
}
