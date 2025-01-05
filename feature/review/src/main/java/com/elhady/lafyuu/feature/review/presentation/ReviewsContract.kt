package com.elhady.lafyuu.feature.review.presentation

import androidx.compose.runtime.Immutable
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.review.presentation.model.ReviewUiModel

@Immutable
data class ReviewsUiState(
    val isLoading: Boolean = false,
    val averageRating: Double = 0.0,
    val reviewsCount: Int = 0,
    val reviews: List<ReviewUiModel> = emptyList(),
    val selectedRatingFilter: Int = 0,
    val showSubmittedMessage: Boolean = false,
    val error: UiText? = null
) {
    val visibleReviews: List<ReviewUiModel>
        get() = if (selectedRatingFilter == 0) reviews else reviews.filter { it.rating == selectedRatingFilter }
}

sealed interface ReviewsUiIntent {
    data class FilterRating(val rating: Int) : ReviewsUiIntent
    data object WriteReviewClicked : ReviewsUiIntent
    data object BackClicked : ReviewsUiIntent
    data object RetryClicked : ReviewsUiIntent
    data object SubmittedMessageShown : ReviewsUiIntent
}

sealed interface ReviewsUiEffect {
    data object NavigateBack : ReviewsUiEffect
    data class NavigateToWriteReview(val productId: String) : ReviewsUiEffect
}