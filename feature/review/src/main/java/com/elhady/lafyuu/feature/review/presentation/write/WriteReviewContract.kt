package com.elhady.lafyuu.feature.review.presentation.write

import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.ui.text.UiText

data class WriteReviewUiState(
    val rating: Int = 0,
    val comment: String = "",
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false
)

sealed interface WriteReviewUiIntent {
    data class RatingChanged(val rating: Int) : WriteReviewUiIntent
    data class CommentChanged(val comment: String) : WriteReviewUiIntent
    data object SubmitClicked : WriteReviewUiIntent
    data object BackClicked : WriteReviewUiIntent
    data object NavigationHandled : WriteReviewUiIntent
}

sealed interface WriteReviewUiEffect {
    data object NavigateBack : WriteReviewUiEffect
    data class ShowSnackbar(val message: UiText, val type: AlertType = AlertType.Error) : WriteReviewUiEffect
}
