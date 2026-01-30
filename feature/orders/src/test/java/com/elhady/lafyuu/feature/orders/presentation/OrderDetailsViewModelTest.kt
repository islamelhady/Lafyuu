package com.elhady.lafyuu.feature.orders.presentation

import androidx.lifecycle.SavedStateHandle
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.orders.domain.model.OrderDetails
import com.elhady.lafyuu.feature.orders.domain.model.OrderHistoryEntry
import com.elhady.lafyuu.feature.orders.domain.model.OrderStep
import com.elhady.lafyuu.feature.orders.domain.model.OrderSummary
import com.elhady.lafyuu.feature.orders.domain.model.orderStepOf
import com.elhady.lafyuu.feature.orders.domain.usecase.GetOrderDetailsUseCase
import io.mockk.coEvery
import io.mockk.mockk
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getOrderDetails: GetOrderDetailsUseCase = mockk()

    private val summary = OrderSummary(
        "order-123",
        "LQNSU346JK",
        "2024-04-28T10:00:00Z",
        null,
        "Packing",
        250.5,
        "Credit Card"
    )
    private val details = OrderDetails(
        orderId = "order-123",
        orderCode = "LQNSU346JK",
        summary = summary,
        history = listOf(OrderHistoryEntry("Packing", "2024-04-28T10:00:00Z", "Prepared"))
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = OrderDetailsViewModel(
        getOrderDetails,
        SavedStateHandle(mapOf(ORDER_ID_ARG to "order-123"))
    )

    @Test
    fun `loads the details on init`() = runTest {
        coEvery { getOrderDetails("order-123") } returns AppResult.Success(details)

        val viewModel = viewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("LQNSU346JK", state.details?.orderCode)
        assertEquals(OrderStep.Packing, state.details?.currentStep)
        assertEquals("$250.50", state.details?.payment?.totalPrice)
    }

    @Test
    fun `failure shows the error and retry recovers`() = runTest {
        coEvery { getOrderDetails("order-123") } returnsMany listOf(
            AppResult.Failure(AppError.Validation("Network error")),
            AppResult.Success(details)
        )

        val viewModel = viewModel()
        advanceUntilIdle()
        assertEquals(UiText.Dynamic("Network error"), viewModel.uiState.value.error)
        assertNull(viewModel.uiState.value.details)

        viewModel.onIntent(OrderDetailsUiIntent.RetryClicked)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertNotNull(viewModel.uiState.value.details)
    }

    @Test
    fun `back emits NavigateBack`() = runTest {
        coEvery { getOrderDetails("order-123") } returns AppResult.Success(details)
        val viewModel = viewModel()
        val effects = mutableListOf<OrderDetailsUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }
        advanceUntilIdle()

        viewModel.onIntent(OrderDetailsUiIntent.BackClicked)
        advanceUntilIdle()

        assertEquals(listOf<OrderDetailsUiEffect>(OrderDetailsUiEffect.NavigateBack), effects)
    }
}