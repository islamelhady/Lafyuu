package com.elhady.lafyuu.feature.review.presentation.model

import com.elhady.lafyuu.feature.review.domain.model.ProductReview
import junit.framework.TestCase.assertEquals
import org.junit.Test
import java.time.ZoneOffset
import java.util.Locale

class ReviewUiModelTest {

    @Test
    fun `formats an ISO timestamp with offset`() {
        assertEquals(
            "April 28, 2024",
            formatReviewDate("2024-04-28T10:23:11Z", Locale.US, ZoneOffset.UTC)
        )
    }

    @Test
    fun `timestamp without offset is treated as UTC`() {
        assertEquals(
            "April 28, 2024",
            formatReviewDate("2024-04-28T10:23:11", Locale.US, ZoneOffset.UTC)
        )
    }

    @Test
    fun `falls back to the raw text when it cannot be parsed`() {
        assertEquals("yesterday", formatReviewDate("yesterday"))
    }

    @Test
    fun `rating is clamped to the valid range`() {
        val review = ProductReview("Nice", 9, "x", "Sara", null)

        assertEquals(5, review.toUiModel().rating)
    }
}