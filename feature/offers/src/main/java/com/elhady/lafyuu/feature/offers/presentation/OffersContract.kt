package com.elhady.lafyuu.feature.offers.presentation

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.core.designsystem.components.element.TabBarItem
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.offers.presentation.model.OfferUiModel

@Immutable
data class OffersUiState(
    val isLoading: Boolean = false,
    val offers: List<OfferUiModel> = emptyList(),
    val error: UiText? = null
)

sealed interface OffersUiIntent {
    data object RetryClicked : OffersUiIntent
    data class BottomTabSelected(val tab: TabBarItem) : OffersUiIntent
}

sealed interface OffersUiEffect {
    data class NavigateToTab(val tabRoute: String) : OffersUiEffect
}
