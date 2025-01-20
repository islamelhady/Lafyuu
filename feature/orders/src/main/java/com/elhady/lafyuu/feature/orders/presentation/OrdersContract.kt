package com.elhady.lafyuu.feature.orders.presentation

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.orders.presentation.model.OrderUiModel

@Immutable
data class OrdersUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val orders: List<OrderUiModel> = emptyList(),
    val error: UiText? = null
)

sealed interface OrdersUiIntent {
    data class SelectOrder(val orderId: String) : OrdersUiIntent
    data object BackClicked : OrdersUiIntent
    data object RetryClicked : OrdersUiIntent
    data object Refresh : OrdersUiIntent
}

sealed interface OrdersUiEffect {
    data object NavigateBack : OrdersUiEffect
    data class NavigateToOrderDetails(val orderId: String) : OrdersUiEffect
    data class ShowSnackbar(val message: UiText, val type: AlertType = AlertType.Error) : OrdersUiEffect
}
