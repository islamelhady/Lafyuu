package com.elhady.lafyuu.feature.profile.presentation

import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.element.TabBarItem
import com.elhady.lafyuu.core.ui.text.UiText

sealed interface AccountUiIntent {
    data object ProfileClicked : AccountUiIntent
    data object OrdersClicked : AccountUiIntent
    data object AddressClicked : AccountUiIntent
    data object PaymentClicked : AccountUiIntent
    data class BottomTabSelected(val tab: TabBarItem) : AccountUiIntent
}

sealed interface AccountUiEffect {
    data object NavigateToProfile : AccountUiEffect
    data object NavigateToOrders : AccountUiEffect
    data object NavigateToAddress : AccountUiEffect
    data class NavigateToTab(val tabRoute: String) : AccountUiEffect
    data class ShowSnackbar(val message: UiText, val type: AlertType = AlertType.Warning) : AccountUiEffect
}
