package com.elhady.lafyuu.feature.review.presentation.presentation.write

import androidx.lifecycle.SavedStateHandle
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.review.domain.usecase.CreateReviewUseCase
import com.elhady.lafyuu.feature.review.navigation.REVIEWS_ARG
import com.elhady.lafyuu.feature.review.presentation.write.WriteReviewUiEffect
import com.elhady.lafyuu.feature.review.presentation.write.WriteReviewUiIntent
import com.elhady.lafyuu.feature.review.presentation.write.WriteReviewViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WriteReviewViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val createReview: CreateReviewUseCase = mockk()
    private lateinit var viewModel: WriteReviewViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = WriteReviewViewModel(createReview,
            SavedStateHandle(mapOf(REVIEWS_ARG to "p-1"))
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.collectEffects(): List<WriteReviewUiEffect> {
        val effects = mutableListOf<WriteReviewUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }
        return effects
    }

    @Test
    fun `submit without a rating shows a snackbar and does not call the use case`() = runTest {
        val effects = collectEffects()

        viewModel.onIntent(WriteReviewUiIntent.SubmitClicked)
        advanceUntilIdle()

        assertTrue(effects.single() is WriteReviewUiEffect.ShowSnackbar)
        coVerify(exactly = 0) { createReview(any(), any(), any()) }
    }

    @Test
    fun `successful submit marks the state as submitted`() = runTest {
        coEvery { createReview("p-1", 4, "Great") } returns AppResult.Success(Unit)

        viewModel.onIntent(WriteReviewUiIntent.RatingChanged(4))
        viewModel.onIntent(WriteReviewUiIntent.CommentChanged("Great"))
        viewModel.onIntent(WriteReviewUiIntent.SubmitClicked)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSubmitted)
        viewModel.onIntent(WriteReviewUiIntent.NavigationHandled)
        assertFalse(viewModel.uiState.value.isSubmitted)
    }

    @Test
    fun `double tap on submit sends one request`() = runTest {
        coEvery { createReview(any(), any(), any()) } coAnswers {
            delay(1_000)
            AppResult.Success(Unit)
        }

        viewModel.onIntent(WriteReviewUiIntent.RatingChanged(5))
        viewModel.onIntent(WriteReviewUiIntent.SubmitClicked)
        viewModel.onIntent(WriteReviewUiIntent.SubmitClicked)
        advanceUntilIdle()

        coVerify(exactly = 1) { createReview(any(), any(), any()) }
    }

    @Test
    fun `failed submit shows an error snackbar and keeps the form`() = runTest {
        coEvery { createReview(any(), any(), any()) } returns AppResult.Failure(AppError.Validation("Failed"))
        val effects = collectEffects()

        viewModel.onIntent(WriteReviewUiIntent.RatingChanged(2))
        viewModel.onIntent(WriteReviewUiIntent.SubmitClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSubmitted)
        assertFalse(viewModel.uiState.value.isLoading)
        val snackbar = effects.single() as WriteReviewUiEffect.ShowSnackbar
        assertEquals(UiText.Dynamic("Failed"), snackbar.message)
    }
}