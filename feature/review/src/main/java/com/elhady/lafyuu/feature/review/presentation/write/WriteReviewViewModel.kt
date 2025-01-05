package com.elhady.lafyuu.feature.review.presentation.write

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.core.ui.text.toUiText
import com.elhady.lafyuu.feature.review.R
import com.elhady.lafyuu.feature.review.domain.usecase.CreateReviewUseCase
import com.elhady.lafyuu.feature.review.navigation.REVIEWS_ARG
import com.elhady.lafyuu.feature.review.presentation.model.MAX_RATING
import dagger.hilt.android.lifecycle.HiltViewModel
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
class WriteReviewViewModel @Inject constructor(
    private val createReview: CreateReviewUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: String = checkNotNull(savedStateHandle.get<String>(REVIEWS_ARG))

    private val _uiState = MutableStateFlow(WriteReviewUiState())
    val uiState: StateFlow<WriteReviewUiState> = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<WriteReviewUiEffect>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val uiEffect: SharedFlow<WriteReviewUiEffect> = _uiEffect.asSharedFlow()

    fun onIntent(intent: WriteReviewUiIntent) {
        when (intent) {
            is WriteReviewUiIntent.RatingChanged -> _uiState.update { it.copy(rating = intent.rating) }
            is WriteReviewUiIntent.CommentChanged -> _uiState.update { it.copy(comment = intent.comment) }
            WriteReviewUiIntent.SubmitClicked -> submit()
            WriteReviewUiIntent.BackClicked -> sendEffect(WriteReviewUiEffect.NavigateBack)
            WriteReviewUiIntent.NavigationHandled -> _uiState.update { it.copy(isSubmitted = false) }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        if (state.rating !in 1..MAX_RATING) {
            sendEffect(WriteReviewUiEffect.ShowSnackbar(UiText.Resource(R.string.please_select_a_rating)))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = createReview(productId, state.rating, state.comment)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, isSubmitted = true) }
                is AppResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.emit(WriteReviewUiEffect.ShowSnackbar(result.error.toUiText()))
                }
            }
        }
    }

    private fun sendEffect(effect: WriteReviewUiEffect) {
        viewModelScope.launch { _uiEffect.emit(effect) }
    }
}
