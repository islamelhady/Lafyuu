package com.elhady.lafyuu.feature.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.usecase.GetOrdersUseCase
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
class OrdersViewModel @Inject constructor(
    private val getOrders: GetOrdersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<OrdersUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<OrdersUiEffect> = _uiEffect.asSharedFlow()

    private var loadJob: Job? = null

    init {
        loadOrders(isUserRefresh = false)
    }

    fun onIntent(intent: OrdersUiIntent) {
        when (intent) {
            is OrdersUiIntent.SelectOrder -> sendEffect(OrdersUiEffect.NavigateToOrderDetails(intent.orderId))
            OrdersUiIntent.BackClicked -> sendEffect(OrdersUiEffect.NavigateBack)
            OrdersUiIntent.RetryClicked -> loadOrders(isUserRefresh = false)
            OrdersUiIntent.Refresh -> loadOrders(isUserRefresh = true)
        }
    }

    private fun loadOrders(isUserRefresh: Boolean) {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.orders.isEmpty(),
                    isRefreshing = isUserRefresh && it.orders.isNotEmpty(),
                    error = null
                )
            }
            when (val result = getOrders()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        orders = result.data.map(OrderSummary::toUiModel)
                    )
                }
                is AppResult.Failure -> {
                    val message = result.error.toUiText()
                    val hadOrders = _uiState.value.orders.isNotEmpty()
                    // With orders on screen a failed refresh is a snackbar, not an empty-state error
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, error = if (hadOrders) null else message)
                    }
                    if (hadOrders) _uiEffect.emit(OrdersUiEffect.ShowSnackbar(message))
                }
            }
        }
    }

    private fun sendEffect(effect: OrdersUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}