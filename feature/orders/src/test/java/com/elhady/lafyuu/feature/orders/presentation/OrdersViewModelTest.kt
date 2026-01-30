package com.elhady.lafyuu.feature.orders.presentation

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.usecase.GetOrdersUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getOrders: GetOrdersUseCase = mockk()

    private fun order(id: String) =
        OrderSummary(id, "CODE-$id", null, null, "Packing", 10.0, "Paypal")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.collectEffects(viewModel: OrdersViewModel): List<OrdersUiEffect> {
        val effects = mutableListOf<OrdersUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }
        return effects
    }

    @Test
    fun `init loads the orders`() = runTest {
        coEvery { getOrders() } returns AppResult.Success(listOf(order("1"), order("2")))

        val viewModel = OrdersViewModel(getOrders)
        advanceUntilIdle()

        assertEquals(listOf("1", "2"), viewModel.uiState.value.orders.map { it.orderId })
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `initial failure sets the error and retry loads again`() = runTest {
        coEvery { getOrders() } returnsMany listOf(
            AppResult.Failure(AppError.Validation("Network error")),
            AppResult.Success(listOf(order("1")))
        )

        val viewModel = OrdersViewModel(getOrders)
        advanceUntilIdle()
        assertEquals(UiText.Dynamic("Network error"), viewModel.uiState.value.error)

        viewModel.onIntent(OrdersUiIntent.RetryClicked)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertEquals(1, viewModel.uiState.value.orders.size)
    }

    @Test
    fun `failed refresh keeps the orders and emits a snackbar`() = runTest {
        coEvery { getOrders() } returnsMany listOf(
            AppResult.Success(listOf(order("1"))),
            AppResult.Failure(AppError.Validation("Network error"))
        )
        val viewModel = OrdersViewModel(getOrders)
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.onIntent(OrdersUiIntent.Refresh)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.orders.size)
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isRefreshing)
        assertEquals(
            listOf<OrdersUiEffect>(OrdersUiEffect.ShowSnackbar(UiText.Dynamic("Network error"))),
            effects
        )
    }

    @Test
    fun `selecting an order emits navigation`() = runTest {
        coEvery { getOrders() } returns AppResult.Success(listOf(order("1")))
        val viewModel = OrdersViewModel(getOrders)
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.onIntent(OrdersUiIntent.SelectOrder("1"))
        advanceUntilIdle()

        assertEquals(listOf<OrdersUiEffect>(OrdersUiEffect.NavigateToOrderDetails("1")), effects)
    }
}