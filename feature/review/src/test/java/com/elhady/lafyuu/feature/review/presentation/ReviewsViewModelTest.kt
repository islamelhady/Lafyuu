package com.elhady.lafyuu.feature.review.presentation

import androidx.lifecycle.SavedStateHandle
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.review.domain.model.ProductReview
import com.elhady.lafyuu.feature.review.domain.model.ProductReviewsInfo
import com.elhady.lafyuu.feature.review.domain.usecase.GetProductReviewsInfoUseCase
import com.elhady.lafyuu.feature.review.navigation.REVIEWS_ARG
import com.elhady.lafyuu.feature.review.navigation.REVIEW_SUBMITTED_KEY
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReviewsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getInfo: GetProductReviewsInfoUseCase = mockk()

    private val info = ProductReviewsInfo(
        averageRating = 4.5,
        reviewsCount = 2,
        reviews = listOf(
            ProductReview("Nice", 5, "2024-04-28T10:00:00Z", "Sara", null),
            ProductReview("Ok", 3, "2024-04-27T10:00:00Z", "Omar", null)
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun handle() = SavedStateHandle(mapOf(REVIEWS_ARG to "p-1"))

    @Test
    fun `init loads reviews`() = runTest {
        coEvery { getInfo("p-1") } returns AppResult.Success(info)

        val viewModel = ReviewsViewModel(getInfo, handle())
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.reviews.size)
        assertEquals(4.5, state.averageRating, 0.001)
    }

    @Test
    fun `failure sets the error and retry loads again`() = runTest {
        coEvery { getInfo("p-1") } returnsMany listOf(
            AppResult.Failure(AppError.Validation("Network error")),
            AppResult.Success(info)
        )

        val viewModel = ReviewsViewModel(getInfo, handle())
        advanceUntilIdle()
        assertEquals(UiText.Dynamic("Network error"), viewModel.uiState.value.error)

        viewModel.onIntent(ReviewsUiIntent.RetryClicked)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertEquals(2, viewModel.uiState.value.reviews.size)
    }

    @Test
    fun `filter keeps only reviews with the selected rating`() = runTest {
        coEvery { getInfo("p-1") } returns AppResult.Success(info)
        val viewModel = ReviewsViewModel(getInfo, handle())
        advanceUntilIdle()

        viewModel.onIntent(ReviewsUiIntent.FilterRating(5))

        assertEquals(listOf("Sara"), viewModel.uiState.value.visibleReviews.map { it.userName })
    }

    @Test
    fun `a submitted review reloads the list and requests the success message`() = runTest {
        coEvery { getInfo("p-1") } returns AppResult.Success(info)
        val handle = handle()
        val viewModel = ReviewsViewModel(getInfo, handle)
        advanceUntilIdle()

        handle[REVIEW_SUBMITTED_KEY] = true
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.showSubmittedMessage)
        assertEquals(false, handle.get<Boolean>(REVIEW_SUBMITTED_KEY))
        coVerify(exactly = 2) { getInfo("p-1") }

        viewModel.onIntent(ReviewsUiIntent.SubmittedMessageShown)
        assertFalse(viewModel.uiState.value.showSubmittedMessage)
    }

    @Test
    fun `WriteReviewClicked emits navigation with the product id`() = runTest {
        coEvery { getInfo("p-1") } returns AppResult.Success(info)
        val viewModel = ReviewsViewModel(getInfo, handle())
        val effects = mutableListOf<ReviewsUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }
        advanceUntilIdle()

        viewModel.onIntent(ReviewsUiIntent.WriteReviewClicked)
        advanceUntilIdle()

        assertEquals(listOf<ReviewsUiEffect>(ReviewsUiEffect.NavigateToWriteReview("p-1")), effects)
    }
}