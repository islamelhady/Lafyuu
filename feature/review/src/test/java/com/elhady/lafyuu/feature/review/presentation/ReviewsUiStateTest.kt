package com.elhady.lafyuu.feature.review.presentation

import com.elhady.lafyuu.feature.review.presentation.model.ReviewUiModel
import junit.framework.TestCase.assertEquals
import org.junit.Test

class ReviewsUiStateTest {

    private fun review(rating: Int) = ReviewUiModel("User", null, rating, "Comment", "date")

    @Test
    fun `filter 0 shows every review`() {
        val state = ReviewsUiState(reviews = listOf(review(5), review(3)))

        assertEquals(2, state.visibleReviews.size)
    }

    @Test
    fun `selected filter shows only matching reviews`() {
        val state = ReviewsUiState(reviews = listOf(review(5), review(3), review(5)), selectedRatingFilter = 5)

        assertEquals(2, state.visibleReviews.size)
    }
}