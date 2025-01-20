package com.elhady.lafyuu.feature.orders.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.orders.domain.usecase.GetOrderDetailsUseCase
import com.elhady.lafyuu.feature.orders.presentation.model.toUiModel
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
class OrderDetailsViewModel @Inject constructor(
    private val getOrderDetails: GetOrderDetailsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderId: String = checkNotNull(savedStateHandle.get<String>(ORDER_ID_ARG))

    private val _uiState = MutableStateFlow(OrderDetailsUiState())
    val uiState: StateFlow<OrderDetailsUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<OrderDetailsUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<OrderDetailsUiEffect> = _uiEffect.asSharedFlow()

    private var loadJob: Job? = null

    init {
        loadDetails()
    }

    fun onIntent(intent: OrderDetailsUiIntent) {
        when (intent) {
            OrderDetailsUiIntent.BackClicked -> viewModelScope.launch { _uiEffect.emit(OrderDetailsUiEffect.NavigateBack) }
            OrderDetailsUiIntent.RetryClicked -> loadDetails()
        }
    }

    private fun loadDetails() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getOrderDetails(orderId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, details = result.data.toUiModel())
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }
}