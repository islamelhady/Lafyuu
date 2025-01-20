package com.elhady.lafyuu.feature.orders.presentation

import Left
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.card.OrderCard
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.element.InfoStateContent
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.orders.R
import com.elhady.lafyuu.feature.orders.presentation.util.CollectEffects

@Composable
fun OrdersRoute(
    onNavigateBack: () -> Unit,
    onNavigateToOrderDetails: (String) -> Unit,
    viewModel: OrdersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            OrdersUiEffect.NavigateBack -> onNavigateBack()
            is OrdersUiEffect.NavigateToOrderDetails -> onNavigateToOrderDetails(effect.orderId)
            is OrdersUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(
                visuals = LafyuuSnackBarVisuals(
                    message = effect.message.asString(context),
                    type = effect.type
                )
            )
        }
    }

    OrdersScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    uiState: OrdersUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (OrdersUiIntent) -> Unit
) {
    LafyuuScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.orders_title),
                leadingIcon = Left,
                onLeadingClick = { onIntent(OrdersUiIntent.BackClicked) }
            )
        }
    ) {
        when {
            uiState.isLoading && uiState.orders.isEmpty() -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Theme.color.blue
            )

            uiState.error != null && uiState.orders.isEmpty() -> InfoStateContent(
                errorMessage = uiState.error.asString(),
                errorType = AlertType.Error,
                onRetryClick = { onIntent(OrdersUiIntent.RetryClicked) },
                modifier = Modifier.align(Alignment.Center)
            )

            uiState.orders.isEmpty() -> InfoStateContent(
                errorMessage = stringResource(R.string.orders_empty),
                errorType = AlertType.Warning,
                onRetryClick = { onIntent(OrdersUiIntent.RetryClicked) },
                modifier = Modifier.align(Alignment.Center)
            )

            else -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { onIntent(OrdersUiIntent.Refresh) },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Theme.space.medium)
                ) {
                    items(uiState.orders, key = { it.orderId }) { order ->
                        OrderCard(
                            orderCode = order.orderCode,
                            updatedAt = order.date,
                            status = order.status,
                            totalPrice = order.totalPrice,
                            paymentMethod = order.paymentMethod,
                            onClick = { onIntent(OrdersUiIntent.SelectOrder(order.orderId)) }
                        )
                    }
                }
            }
        }
    }
}