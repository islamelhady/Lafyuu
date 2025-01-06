package com.elhady.lafyuu.feature.offers.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.card.Banner
import com.elhady.lafyuu.core.designsystem.components.card.InformationCard
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.element.InfoStateContent
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.element.NavigationBottomBar
import com.elhady.lafyuu.core.designsystem.components.element.defaultTabBarItems
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.offers.R
import com.elhady.lafyuu.feature.offers.presentation.util.CollectEffects

@Composable
fun OffersRoute(
    onNavigateToTab: (String) -> Unit,
    cartItemCount: Int,
    selectedTab: String,
    viewModel: OffersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            is OffersUiEffect.NavigateToTab -> onNavigateToTab(effect.tabRoute)
        }
    }

    OffersScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        cartItemCount = cartItemCount,
        selectedTab = selectedTab
    )
}

@Composable
fun OffersScreen(
    uiState: OffersUiState,
    onIntent: (OffersUiIntent) -> Unit,
    cartItemCount: Int,
    selectedTab: String
) {
    LafyuuScaffold(
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.offers_title),
                onLeadingClick = {}
            )
        },
        bottomBar = {
            NavigationBottomBar(
                tabs = defaultTabBarItems.map { tab ->
                    if (tab.route == "cart") {
                        tab.copy(badgeCount = cartItemCount.takeIf { it > 0 })
                    } else {
                        tab
                    }
                },
                selectedTab = selectedTab,
                onTabSelected = { onIntent(OffersUiIntent.BottomTabSelected(it)) }
            )
        }
    ) {
        when {
            uiState.isLoading && uiState.offers.isEmpty() -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Theme.color.blue
            )

            uiState.error != null && uiState.offers.isEmpty() -> InfoStateContent(
                errorMessage = uiState.error.asString(),
                onRetryClick = { onIntent(OffersUiIntent.RetryClicked) },
                errorType = AlertType.Error,
                modifier = Modifier.align(Alignment.Center)
            )

            uiState.offers.isEmpty() -> InfoStateContent(
                errorMessage = stringResource(R.string.offers_empty),
                onRetryClick = { onIntent(OffersUiIntent.RetryClicked) },
                errorType = AlertType.Warning,
                modifier = Modifier.align(Alignment.Center)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Theme.space.large),
                verticalArrangement = Arrangement.spacedBy(Theme.space.large)
            ) {
                item {
                    InformationCard(information = stringResource(R.string.offers_coupon_promo))
                }
                items(uiState.offers, key = { it.id }) { offer ->
                    Banner(
                        title = offer.title,
                        subtitle = offer.subtitle,
                        imageUrl = offer.imageUrl
                    )
                }
            }
        }
    }
}
