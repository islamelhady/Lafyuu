package com.elhady.lafyuu.feature.offers.data.presentation

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.designsystem.components.element.TabBarItem
import com.elhady.lafyuu.core.designsystem.icons.Search
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.offers.domain.model.Offer
import com.elhady.lafyuu.feature.offers.domain.usecase.GetOffersUseCase
import com.elhady.lafyuu.feature.offers.presentation.OffersUiEffect
import com.elhady.lafyuu.feature.offers.presentation.OffersUiIntent
import com.elhady.lafyuu.feature.offers.presentation.OffersViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OffersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getOffers: GetOffersUseCase = mockk()

    private val offers = listOf(Offer("1", "Summer", "50% off", null))

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init loads offers as ui models`() = runTest {
        coEvery { getOffers() } returns AppResult.Success(offers)

        val viewModel = OffersViewModel(getOffers)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Summer", state.offers.single().title)
        assertEquals("50% off", state.offers.single().subtitle)
        assertNull(state.error)
    }

    @Test
    fun `failure sets the error and retry loads again`() = runTest {
        coEvery { getOffers() } returnsMany listOf(
            AppResult.Failure(AppError.Validation("Network error")),
            AppResult.Success(offers)
        )

        val viewModel = OffersViewModel(getOffers)
        advanceUntilIdle()
        assertEquals(UiText.Dynamic("Network error"), viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.offers.isEmpty())

        viewModel.onIntent(OffersUiIntent.RetryClicked)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertEquals(1, viewModel.uiState.value.offers.size)
    }

    @Test
    fun `retry while loading does not start a second request`() = runTest {
        coEvery { getOffers() } coAnswers {
            delay(1_000)
            AppResult.Success(offers)
        }

        val viewModel = OffersViewModel(getOffers)
        advanceTimeBy(100)
        viewModel.onIntent(OffersUiIntent.RetryClicked)
        advanceUntilIdle()

        coVerify(exactly = 1) { getOffers() }
    }

    @Test
    fun `BottomTabSelected emits NavigateToTab`() = runTest {
        coEvery { getOffers() } returns AppResult.Success(offers)
        val viewModel = OffersViewModel(getOffers)
        val effects = mutableListOf<OffersUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }
        advanceUntilIdle()

        viewModel.onIntent(OffersUiIntent.BottomTabSelected(
            TabBarItem(
                "Explore",
                Search,
                route = "explore"
            )
        ))
        advanceUntilIdle()

        assertEquals(listOf<OffersUiEffect>(OffersUiEffect.NavigateToTab("explore")), effects)
    }
}