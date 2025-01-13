package com.elhady.lafyuu.feature.profile.presentation

import Left
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.components.appbar.SingleTopAppBar
import com.elhady.lafyuu.core.designsystem.components.button.DefaultButton
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.other.LafyuuSnackBarVisuals
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.components.textfield.LafyuuFieldState
import com.elhady.lafyuu.core.designsystem.components.textfield.PasswordTextField
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.profile.R
import com.elhady.lafyuu.feature.profile.presentation.util.CollectEffects

@Composable
fun ChangePasswordRoute(
    onNavigateBack: () -> Unit,
    onPasswordChanged: () -> Unit,
    viewModel: ChangePasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val currentOnPasswordChanged by rememberUpdatedState(onPasswordChanged)

    CollectEffects(viewModel.uiEffect) { effect ->
        when (effect) {
            ChangePasswordUiEffect.NavigateBack -> onNavigateBack()
            is ChangePasswordUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(
                visuals = LafyuuSnackBarVisuals(
                    message = effect.message.asString(context),
                    type = effect.type
                )
            )
        }
    }

    LaunchedEffect(uiState.isPasswordChanged) {
        if (uiState.isPasswordChanged) {
            currentOnPasswordChanged()
            viewModel.onIntent(ChangePasswordUiIntent.NavigationHandled)
        }
    }

    ChangePasswordScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun ChangePasswordScreen(
    uiState: ChangePasswordUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ChangePasswordUiIntent) -> Unit
) {
    LafyuuScaffold(
        snackbarHostState = snackbarHostState,
        topBar = {
            SingleTopAppBar(
                title = stringResource(R.string.change_password_title),
                leadingIcon = Left,
                onLeadingClick = { onIntent(ChangePasswordUiIntent.BackClicked) }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Theme.color.backgroundWhite)
                    .padding(Theme.space.large)
            ) {
                DefaultButton(
                    caption = stringResource(R.string.change_password_save),
                    isLoading = uiState.isLoading,
                    onClick = { onIntent(ChangePasswordUiIntent.SubmitClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Theme.space.large)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(Theme.space.medium)
        ) {
            PasswordField(
                label = stringResource(R.string.change_password_old),
                value = uiState.currentPassword,
                error = uiState.currentPasswordError,
                onValueChange = { onIntent(ChangePasswordUiIntent.CurrentPasswordChanged(it)) }
            )
            PasswordField(
                label = stringResource(R.string.change_password_new),
                value = uiState.newPassword,
                error = uiState.newPasswordError,
                onValueChange = { onIntent(ChangePasswordUiIntent.NewPasswordChanged(it)) }
            )
            PasswordField(
                label = stringResource(R.string.change_password_new_again),
                value = uiState.confirmNewPassword,
                error = uiState.confirmPasswordError,
                onValueChange = { onIntent(ChangePasswordUiIntent.ConfirmNewPasswordChanged(it)) }
            )
        }
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    error: UiText?,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Theme.space.medium)) {
        LafyuuText(
            text = label,
            style = Theme.typography.heading5,
            color = Theme.color.neutralDark
        )
        PasswordTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = label,
            state = if (error != null) LafyuuFieldState.Error else LafyuuFieldState.Default,
            errorMessage = error?.asString(),
            modifier = Modifier.padding(bottom = Theme.space.large)
        )
    }
}