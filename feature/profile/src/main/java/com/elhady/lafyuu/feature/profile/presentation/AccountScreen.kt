package com.elhady.lafyuu.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.element.NavigationBottomBar
import com.elhady.lafyuu.core.designsystem.components.element.defaultTabBarItems
import com.elhady.lafyuu.core.designsystem.components.list.SingleListItem
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.designsystem.icons.Bag
import com.elhady.lafyuu.core.designsystem.icons.CreditCard
import com.elhady.lafyuu.core.designsystem.icons.Location
import com.elhady.lafyuu.core.designsystem.icons.User
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.feature.profile.R
import com.elhady.lafyuu.feature.profile.presentation.util.CollectEffects

@Composable
fun AccountRoute(
    onNavigateToProfile: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToAddress: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    cartItemCount: Int,
    selectedTab: String = ACCOUNT_ROUTE,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            AccountUiEffect.NavigateToProfile -> onNavigateToProfile()
            AccountUiEffect.NavigateToOrders -> onNavigateToOrders()
            AccountUiEffect.NavigateToAddress -> onNavigateToAddress()
            is AccountUiEffect.NavigateToTab -> onNavigateToTab(effect.tabRoute)
            is AccountUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(
                visuals = LafyuuSnackBarVisuals(
                    message = effect.message.asString(context),
                    type = effect.type
                )
            )
        }
    }

    AccountScreen(
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        cartItemCount = cartItemCount,
        selectedTab = selectedTab
    )
}

@Composable
fun AccountScreen(
    snackbarHostState: SnackbarHostState,
    onIntent: (AccountUiIntent) -> Unit,
    cartItemCount: Int,
    selectedTab: String = ACCOUNT_ROUTE
) {
    LafyuuScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.account_title),
                leadingIcon = null,
                onLeadingClick = {}
            )
        },
        bottomBar = {
            NavigationBottomBar(
                tabs = defaultTabBarItems,
                selectedTab = selectedTab,
                onTabSelected = { onIntent(AccountUiIntent.BottomTabSelected(it)) }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Theme.color.backgroundWhite, shape = Theme.corner.small)
                .padding(Theme.space.large)
        ) {
            SingleListItem(
                title = stringResource(R.string.account_profile),
                leadingIcon = User,
                leadingIconTint = Theme.color.blue,
                onClick = { onIntent(AccountUiIntent.ProfileClicked) }
            )
            SingleListItem(
                title = stringResource(R.string.account_order),
                leadingIcon = Bag,
                leadingIconTint = Theme.color.blue,
                onClick = { onIntent(AccountUiIntent.OrdersClicked) }
            )
            SingleListItem(
                title = stringResource(R.string.account_address),
                leadingIcon = Location,
                leadingIconTint = Theme.color.blue,
                onClick = { onIntent(AccountUiIntent.AddressClicked) }
            )
            SingleListItem(
                title = stringResource(R.string.account_payment),
                leadingIcon = CreditCard,
                leadingIconTint = Theme.color.blue,
                onClick = { onIntent(AccountUiIntent.PaymentClicked) }
            )
        }
    }
}