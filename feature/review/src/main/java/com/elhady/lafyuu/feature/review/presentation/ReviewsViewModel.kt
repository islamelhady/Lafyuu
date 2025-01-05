package com.elhady.lafyuu.feature.review.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.review.domain.usecase.GetProductReviewsInfoUseCase
import com.elhady.lafyuu.feature.review.navigation.REVIEWS_ARG
import com.elhady.lafyuu.feature.review.navigation.REVIEW_SUBMITTED_KEY
import com.elhady.lafyuu.feature.review.presentation.model.toUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    private val getProductReviewsInfo: GetProductReviewsInfoUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: String = checkNotNull(savedStateHandle.get<String>(REVIEWS_ARG))

    private val _uiState = MutableStateFlow(ReviewsUiState())
    val uiState: StateFlow<ReviewsUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<ReviewsUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<ReviewsUiEffect> = _uiEffect.asSharedFlow()

    private var loadJob: Job? = null

    init {
        loadReviews()
        observeSubmittedReview()
    }

    fun onIntent(intent: ReviewsUiIntent) {
        when (intent) {
            is ReviewsUiIntent.FilterRating ->
                _uiState.update { it.copy(selectedRatingFilter = intent.rating) }
            ReviewsUiIntent.WriteReviewClicked ->
                sendEffect(ReviewsUiEffect.NavigateToWriteReview(productId))
            ReviewsUiIntent.BackClicked -> sendEffect(ReviewsUiEffect.NavigateBack)
            ReviewsUiIntent.RetryClicked -> loadReviews()
            ReviewsUiIntent.SubmittedMessageShown ->
                _uiState.update { it.copy(showSubmittedMessage = false) }
        }
    }

    private fun observeSubmittedReview() {
        viewModelScope.launch {
            savedStateHandle.getStateFlow(REVIEW_SUBMITTED_KEY, false).collect { submitted ->
                if (submitted) {
                    savedStateHandle[REVIEW_SUBMITTED_KEY] = false
                    _uiState.update { it.copy(showSubmittedMessage = true) }
                    loadReviews(forceRefresh = true)
                }
            }
        }
    }

    private fun loadReviews(forceRefresh: Boolean = false) {
        if (!forceRefresh && loadJob?.isActive == true) return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getProductReviewsInfo(productId)) {
                is AppResult.Success -> {
                    val info = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            averageRating = info.averageRating,
                            reviewsCount = info.reviewsCount,
                            reviews = info.reviews.map { review -> review.toUiModel() }
                        )
                    }
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = result.error.toUiText())
                }
            }
        }
    }

    private fun sendEffect(effect: ReviewsUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}
