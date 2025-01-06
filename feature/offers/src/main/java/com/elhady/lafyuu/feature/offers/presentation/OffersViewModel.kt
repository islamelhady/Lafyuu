package com.elhady.lafyuu.feature.offers.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.offers.domain.model.Offer
import com.elhady.lafyuu.feature.offers.domain.usecase.GetOffersUseCase
import com.elhady.lafyuu.feature.offers.presentation.model.toUiModel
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
class OffersViewModel @Inject constructor(
    private val getOffers: GetOffersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OffersUiState())
    val uiState: StateFlow<OffersUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<OffersUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<OffersUiEffect> = _uiEffect.asSharedFlow()

    private var loadJob: Job? = null

    init {
        loadOffers()
    }

    fun onIntent(intent: OffersUiIntent) {
        when (intent) {
            OffersUiIntent.RetryClicked -> loadOffers()
            is OffersUiIntent.BottomTabSelected ->
                sendEffect(OffersUiEffect.NavigateToTab(intent.tab.route))
        }
    }

    private fun loadOffers() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getOffers()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, offers = result.data.map(Offer::toUiModel))
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }

    private fun sendEffect(effect: OffersUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}
