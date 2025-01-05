package com.elhady.lafyuu.feature.review.presentation.write

import Left
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.button.DefaultButton
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.designsystem.components.other.RatingBar
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.components.textfield.TextAreaField
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.feature.review.R
import com.elhady.lafyuu.feature.review.presentation.util.CollectEffects

@Composable
fun WriteReviewRoute(
    onNavigateBack: () -> Unit,
    onReviewSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WriteReviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val currentOnReviewSubmitted by rememberUpdatedState(onReviewSubmitted)

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            WriteReviewUiEffect.NavigateBack -> onNavigateBack()
            is WriteReviewUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(
                visuals = LafyuuSnackBarVisuals(
                    message = effect.message.asString(context),
                    type = effect.type
                )
            )
        }
    }

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) {
            currentOnReviewSubmitted()
            viewModel.onIntent(WriteReviewUiIntent.NavigationHandled)
        }
    }

    WriteReviewScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun WriteReviewScreen(
    uiState: WriteReviewUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (WriteReviewUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    LafyuuScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.review_write_title),
                leadingIcon = Left,
                onLeadingClick = { onIntent(WriteReviewUiIntent.BackClicked) }
            )
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().padding(Theme.space.large)) {
                DefaultButton(
                    caption = stringResource(R.string.review_submit),
                    isLoading = uiState.isLoading,
                    onClick = { onIntent(WriteReviewUiIntent.SubmitClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(Theme.space.large)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(Theme.space.large)
        ) {
            LafyuuText(
                text = stringResource(R.string.review_write_prompt),
                style = Theme.typography.heading5,
                color = Theme.color.neutralDark
            )
            RatingBar(
                rating = uiState.rating,
                iconSize = Theme.size.iconLarge,
                showRatingText = true,
                onRatingChanged = { newRating -> onIntent(WriteReviewUiIntent.RatingChanged(newRating.toInt())) }
            )
            LafyuuText(
                text = stringResource(R.string.review_write_label),
                style = Theme.typography.heading5,
                color = Theme.color.neutralDark
            )
            TextAreaField(
                value = uiState.comment,
                onValueChange = { onIntent(WriteReviewUiIntent.CommentChanged(it)) },
                placeholder = stringResource(R.string.review_write_placeholder),
                modifier = Modifier.fillMaxWidth().height(160.dp)
            )
        }
    }
}
