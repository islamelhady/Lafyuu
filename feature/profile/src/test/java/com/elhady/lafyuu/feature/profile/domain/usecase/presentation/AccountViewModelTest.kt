package com.elhady.lafyuu.feature.profile.domain.usecase.presentation

import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.element.TabBarItem
import com.elhady.lafyuu.core.designsystem.icons.Search
import com.elhady.lafyuu.feature.profile.presentation.AccountUiEffect
import com.elhady.lafyuu.feature.profile.presentation.AccountUiIntent
import com.elhady.lafyuu.feature.profile.presentation.AccountViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `intents map to effects`() = runTest {
        val viewModel = AccountViewModel()
        val effects = mutableListOf<AccountUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }

        viewModel.onIntent(AccountUiIntent.ProfileClicked)
        viewModel.onIntent(AccountUiIntent.OrdersClicked)
        viewModel.onIntent(AccountUiIntent.AddressClicked)
        viewModel.onIntent(AccountUiIntent.BottomTabSelected(
            TabBarItem(
                "Home",
                Search,
                route = "home"
            )
        ))
        advanceUntilIdle()

        assertEquals(
            listOf(
                AccountUiEffect.NavigateToProfile,
                AccountUiEffect.NavigateToOrders,
                AccountUiEffect.NavigateToAddress,
                AccountUiEffect.NavigateToTab("home")
            ),
            effects
        )
    }

    @Test
    fun `payment shows a warning snackbar`() = runTest {
        val viewModel = AccountViewModel()
        val effects = mutableListOf<AccountUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }

        viewModel.onIntent(AccountUiIntent.PaymentClicked)
        advanceUntilIdle()

        assertTrue((effects.single() as AccountUiEffect.ShowSnackbar).type == AlertType.Warning)
    }
}