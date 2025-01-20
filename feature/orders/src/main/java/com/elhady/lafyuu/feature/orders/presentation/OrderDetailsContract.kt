package com.elhady.lafyuu.feature.orders.presentation

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.orders.presentation.model.OrderDetailsUiModel

@Immutable
data class OrderDetailsUiState(
    val isLoading: Boolean = false,
    val details: OrderDetailsUiModel? = null,
    val error: UiText? = null
)

sealed interface OrderDetailsUiIntent {
    data object BackClicked : OrderDetailsUiIntent
    data object RetryClicked : OrderDetailsUiIntent
}

sealed interface OrderDetailsUiEffect {
    data object NavigateBack : OrderDetailsUiEffect
}