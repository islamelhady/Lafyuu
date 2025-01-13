package com.elhady.lafyuu.feature.profile.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.profile.domain.usecase.GetUserProfileUseCase
import com.elhady.lafyuu.feature.profile.domain.usecase.LogoutUseCase
import com.elhady.lafyuu.feature.profile.presentation.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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
class ProfileViewModel @Inject constructor(
    private val getUserProfile: GetUserProfileUseCase,
    private val logout: LogoutUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<ProfileUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<ProfileUiEffect> = _uiEffect.asSharedFlow()

    private var loadJob: Job? = null

    init {
        loadProfile()
        observePasswordChanged()
    }

    fun onIntent(intent: ProfileUiIntent) {
        when (intent) {
            ProfileUiIntent.RetryClicked -> loadProfile()
            ProfileUiIntent.ChangePasswordClicked -> sendEffect(ProfileUiEffect.NavigateToChangePassword)
            ProfileUiIntent.BackClicked -> sendEffect(ProfileUiEffect.NavigateBack)
            ProfileUiIntent.LogoutClicked -> {
                if (!_uiState.value.isLoggingOut) _uiState.update { it.copy(showLogoutConfirmation = true) }
            }
            ProfileUiIntent.LogoutDismissed -> _uiState.update { it.copy(showLogoutConfirmation = false) }
            ProfileUiIntent.LogoutConfirmed -> performLogout()
            ProfileUiIntent.PasswordChangedMessageShown ->
                _uiState.update { it.copy(showPasswordChangedMessage = false) }
            ProfileUiIntent.NavigationHandled -> _uiState.update { it.copy(isLoggedOut = false) }
        }
    }

    private fun loadProfile() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getUserProfile()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, user = result.data.toUiModel())
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }

    private fun performLogout() {
        if (_uiState.value.isLoggingOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(showLogoutConfirmation = false, isLoggingOut = true) }
            when (val result = logout()) {
                is AppResult.Success ->
                    _uiState.update { it.copy(isLoggingOut = false, isLoggedOut = true) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoggingOut = false) }
                    _uiEffect.emit(ProfileUiEffect.ShowSnackbar(result.error.toUiText()))
                }
            }
        }
    }

    private fun observePasswordChanged() {
        viewModelScope.launch {
            savedStateHandle.getStateFlow(PASSWORD_CHANGED_KEY, false).collect { changed ->
                if (changed) {
                    savedStateHandle[PASSWORD_CHANGED_KEY] = false
                    _uiState.update { it.copy(showPasswordChangedMessage = true) }
                }
            }
        }
    }

    private fun sendEffect(effect: ProfileUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}