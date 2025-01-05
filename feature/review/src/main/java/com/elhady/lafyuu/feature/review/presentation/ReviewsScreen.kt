package com.elhady.lafyuu.feature.review.presentation

import Left
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.R as DesignR
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.button.DefaultButton
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.element.FilterReviewBar
import com.elhady.lafyuu.core.designsystem.components.element.InfoStateContent
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.element.ReviewCard
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.designsystem.components.other.RatingBar
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.review.R
import com.elhady.lafyuu.feature.review.presentation.util.CollectEffects
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ReviewsRoute(
    onNavigateBack: () -> Unit,
    onNavigateToWriteReview: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val submittedMessage = stringResource(R.string.review_submitted_successfully)

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            ReviewsUiEffect.NavigateBack -> onNavigateBack()
            is ReviewsUiEffect.NavigateToWriteReview -> onNavigateToWriteReview(effect.productId)
        }
    }

    // Consume first, then show from a separate scope: the flag flip would cancel this effect
    LaunchedEffect(uiState.showSubmittedMessage) {
        if (uiState.showSubmittedMessage) {
            viewModel.onIntent(ReviewsUiIntent.SubmittedMessageShown)
            scope.launch {
                snackbarHostState.showSnackbar(
                    visuals = LafyuuSnackBarVisuals(message = submittedMessage, type = AlertType.Success)
                )
            }
        }
    }

    ReviewsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun ReviewsScreen(
    uiState: ReviewsUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ReviewsUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    LafyuuScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            SingleTopAppBar(
                title = pluralStringResource(R.plurals.review_count, uiState.reviewsCount, uiState.reviewsCount),
                leadingIcon = Left,
                onLeadingClick = { onIntent(ReviewsUiIntent.BackClicked) }
            )
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().padding(Theme.space.large)) {
                DefaultButton(
                    caption = stringResource(R.string.review_write_title),
                    onClick = { onIntent(ReviewsUiIntent.WriteReviewClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) {
        Box(modifier = modifier.fillMaxSize().padding(Theme.space.large)) {
            when {
                uiState.isLoading && uiState.reviews.isEmpty() -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Theme.color.blue
                )

                uiState.error != null && uiState.reviews.isEmpty() -> InfoStateContent(
                    errorMessage = uiState.error.asString(),
                    onRetryClick = { onIntent(ReviewsUiIntent.RetryClicked) },
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> ReviewsContent(uiState = uiState, onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun ReviewsContent(
    uiState: ReviewsUiState,
    onIntent: (ReviewsUiIntent) -> Unit
) {
    val visibleReviews = uiState.visibleReviews

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Theme.space.large)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Theme.space.medium)
        ) {
            RatingBar(
                rating = uiState.averageRating.roundToInt(),
                iconSize = Theme.size.iconMedium
            )
            LafyuuText(
                text = String.format(Locale.getDefault(), "%.1f", uiState.averageRating),
                style = Theme.typography.heading3,
                color = Theme.color.neutralDark
            )
            LafyuuText(
                text = "(${pluralStringResource(R.plurals.review_count, uiState.reviewsCount, uiState.reviewsCount)})",
                style = Theme.typography.normalTextRegular,
                color = Theme.color.neutralGrey
            )
        }

        FilterReviewBar(
            selectedStars = uiState.selectedRatingFilter,
            onFilterSelected = { onIntent(ReviewsUiIntent.FilterRating(it)) }
        )

        if (visibleReviews.isEmpty()) {
            InfoStateContent(
                errorMessage = stringResource(
                    if (uiState.reviews.isEmpty()) R.string.review_no_reviews_yet
                    else R.string.review_no_reviews_for_filter
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            // The API returns no review id, so there is no stable key to use here
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = Theme.space.large),
                verticalArrangement = Arrangement.spacedBy(Theme.space.medium)
            ) {
                items(visibleReviews) { review ->
                    ReviewCard(
                        userName = review.userName,
                        avatarUrl = DesignR.drawable.img_profile_boy,
                        avatarImageUrl = review.avatarUrl,
                        rating = review.rating,
                        comment = review.comment,
                        date = review.date
                    )
                }
            }
        }
    }
}
