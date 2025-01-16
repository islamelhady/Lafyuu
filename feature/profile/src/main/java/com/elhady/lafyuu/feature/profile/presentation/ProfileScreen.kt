package com.elhady.lafyuu.feature.profile.presentation

import Left
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.designsystem.components.element.InfoStateContent
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.list.SingleListItem
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.icons.Password
import com.elhady.lafyuu.core.designsystem.icons.User
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.profile.R
import com.elhady.lafyuu.feature.profile.presentation.model.UserUiModel
import com.elhady.lafyuu.feature.profile.presentation.util.CollectEffects
import kotlinx.coroutines.launch

@Composable
fun ProfileRoute(
    onNavigateToChangePassword: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val passwordChangedMessage = stringResource(R.string.password_changed_successfully)

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            ProfileUiEffect.NavigateToChangePassword -> onNavigateToChangePassword()
            ProfileUiEffect.NavigateBack -> onNavigateBack()
            is ProfileUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(
                visuals = LafyuuSnackBarVisuals(
                    message = effect.message.asString(context),
                    type = effect.type
                )
            )
        }
    }

    // Consume first, then show from a separate scope: the flag flip would cancel this effect
    LaunchedEffect(uiState.showPasswordChangedMessage) {
        if (uiState.showPasswordChangedMessage) {
            viewModel.onIntent(ProfileUiIntent.PasswordChangedMessageShown)
            scope.launch {
                snackbarHostState.showSnackbar(
                    visuals = LafyuuSnackBarVisuals(message = passwordChangedMessage, type = AlertType.Success)
                )
            }
        }
    }

    ProfileScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ProfileUiIntent) -> Unit
) {
    LafyuuScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.profile_title),
                leadingIcon = Left,
                onLeadingClick = { onIntent(ProfileUiIntent.BackClicked) }
            )
        }
    ) {
        when {
            uiState.isLoading && uiState.user == null -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Theme.color.blue
            )

            uiState.user == null && uiState.error != null -> InfoStateContent(
                errorMessage = uiState.error.asString(),
                onRetryClick = { onIntent(ProfileUiIntent.RetryClicked) },
                modifier = Modifier.align(Alignment.Center)
            )

            else -> Box(modifier = Modifier.fillMaxSize()) {
                ProfileContent(user = uiState.user, onIntent = onIntent)
                if (uiState.isLoggingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Theme.color.blue
                    )
                }
            }
        }
    }

    if (uiState.showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { onIntent(ProfileUiIntent.LogoutDismissed) },
            title = { Text(stringResource(R.string.profile_logout_confirm_title)) },
            text = { Text(stringResource(R.string.profile_logout_confirm_message)) },
            confirmButton = {
                TextButton(onClick = { onIntent(ProfileUiIntent.LogoutConfirmed) }) {
                    Text(stringResource(R.string.profile_logout))
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(ProfileUiIntent.LogoutDismissed) }) {
                    Text(stringResource(R.string.profile_cancel))
                }
            }
        )
    }
}

@Composable
private fun ProfileContent(
    user: UserUiModel?,
    onIntent: (ProfileUiIntent) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Theme.space.large)
    ) {
        user?.let {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Theme.color.backgroundWhite, shape = Theme.corner.small)
                    .padding(Theme.space.large),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Theme.space.medium)
            ) {
                ProfileAvatar(avatarUrl = it.avatarUrl)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LafyuuText(
                        text = it.fullName,
                        style = Theme.typography.heading5,
                        color = Theme.color.neutralDark
                    )
                    LafyuuText(
                        text = it.email,
                        style = Theme.typography.normalTextRegular,
                        color = Theme.color.neutralGrey
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Theme.color.backgroundWhite, shape = Theme.corner.small)
                .padding(Theme.space.large),
            verticalArrangement = Arrangement.spacedBy(Theme.space.large)
        ) {
            SingleListItem(
                title = stringResource(R.string.profile_change_password),
                subtitle = "***********",
                showChevron = true,
                onClick = { onIntent(ProfileUiIntent.ChangePasswordClicked) },
                leadingIcon = Password,
                leadingIconTint = Theme.color.blue
            )
            SingleListItem(
                title = stringResource(R.string.profile_logout),
                subtitle = stringResource(R.string.profile_logout),
                showChevron = true,
                onClick = { onIntent(ProfileUiIntent.LogoutClicked) },
                leadingIcon = Icons.AutoMirrored.Filled.Logout,
                leadingIconTint = Theme.color.error
            )
        }
    }
}

@Composable
private fun ProfileAvatar(avatarUrl: String?) {
    val fallback: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Theme.color.blue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = User,
                contentDescription = null,
                tint = Theme.color.blue,
                modifier = Modifier.size(32.dp)
            )
        }
    }

    Box(modifier = Modifier.size(60.dp).clip(CircleShape)) {
        if (avatarUrl == null) {
            fallback()
        } else {
            SubcomposeAsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { fallback() },
                error = { fallback() }
            )
        }
    }
}