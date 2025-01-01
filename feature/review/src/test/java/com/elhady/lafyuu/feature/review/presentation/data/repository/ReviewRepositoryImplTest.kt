package com.elhady.lafyuu.feature.review.presentation.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.review.data.remote.ReviewApi
import com.elhady.lafyuu.feature.review.data.remote.model.CreateReviewRequestDto
import com.elhady.lafyuu.feature.review.data.remote.model.CreateReviewResponseDto
import com.elhady.lafyuu.feature.review.data.remote.model.GetProductReviewsResponseDto
import com.elhady.lafyuu.feature.review.data.remote.model.PagedListOfUserReviewDto
import com.elhady.lafyuu.feature.review.data.remote.model.UserReviewDto
import com.elhady.lafyuu.feature.review.data.repository.ReviewRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ReviewRepositoryImplTest {

    private val reviewApi: ReviewApi = mockk()
    private val safeApiCaller: SafeApiCaller = mockk {
        coEvery { call<Any>(any()) } coAnswers {
            AppResult.Success((firstArg() as suspend () -> Any).invoke())
        }
    }
    private val repository = ReviewRepositoryImpl(reviewApi, safeApiCaller)

    @Test
    fun `getProductReviewsInfo maps the response`() = runTest {
        coEvery { reviewApi.getProductReviews("p-1", 1, 50) } returns GetProductReviewsResponseDto(
            averageRating = 4.5,
            reviewsCount = 1,
            reviews = PagedListOfUserReviewDto(
                items = listOf(UserReviewDto("Nice", 5, "2024-04-28T10:00:00Z", "Sara", null))
            )
        )

        val result = repository.getProductReviewsInfo("p-1", 1, 50)

        val info = (result as AppResult.Success).data
        assertEquals(4.5, info.averageRating, 0.001)
        assertEquals("Sara", info.reviews.single().userName)
    }

    @Test
    fun `createReview sends rating and comment`() = runTest {
        coEvery { reviewApi.createReview("p-1",
            CreateReviewRequestDto(rating = 4, comment = "Great")
        ) } returns
                CreateReviewResponseDto(message = "ok", id = "r-1")

        val result = repository.createReview("p-1", 4, "Great")

        assertTrue(result is AppResult.Success)
        coVerify(exactly = 1) { reviewApi.createReview("p-1", CreateReviewRequestDto(4, "Great")) }
    }
}