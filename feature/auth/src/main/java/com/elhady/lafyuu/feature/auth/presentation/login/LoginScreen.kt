package com.elhady.lafyuu.feature.auth.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.R
import com.elhady.lafyuu.core.designsystem.components.button.DefaultButton
import com.elhady.lafyuu.core.designsystem.components.button.SocialButton
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.element.OrDivider
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerExtraLarge
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerLarge
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerMedium
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerSmall
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.components.textfield.EmailTextField
import com.elhady.lafyuu.core.designsystem.components.textfield.PasswordTextField
import com.elhady.lafyuu.core.designsystem.icons.Google
import com.elhady.lafyuu.core.designsystem.theme.LafyuuTheme
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.auth.presentation.util.CollectSnackbarMessages
import com.elhady.lafyuu.feature.auth.presentation.util.ConsumeFlag
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val googleSignInHelper = remember(context) { GoogleSignInHelper(context) }

    CollectSnackbarMessages(viewModel.snackbarMessages, snackbarHostState)

    ConsumeFlag(
        flag = uiState.isLoggedIn,
        onConsumed = { viewModel.onIntent(LoginUiIntent.NavigationHandled) },
        onFlag = onNavigateToHome
    )

    LoginContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onGoogleSignInClick = {
            scope.launch {
                when (val result = googleSignInHelper.getIdToken()) {
                    is GoogleSignInResult.Success ->
                        viewModel.onIntent(LoginUiIntent.GoogleIdTokenReceived(result.idToken))
                    is GoogleSignInResult.Failure ->
                        viewModel.onIntent(LoginUiIntent.GoogleSignInFailed(result.message))
                    GoogleSignInResult.Cancelled -> Unit
                }
            }
        },
        onNavigateToRegister = onNavigateToRegister,
        onNavigateToForgotPassword = onNavigateToForgotPassword
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (LoginUiIntent) -> Unit,
    onGoogleSignInClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    LafyuuScaffold(snackbarHostState = snackbarHostState) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Theme.space.large)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painter = painterResource(R.drawable.logo), contentDescription = "Logo")
            VerticalSpacerLarge()
            LafyuuText(
                text = "Welcome to Lafyuu",
                style = Theme.typography.heading4,
                color = Theme.color.neutralDark
            )
            VerticalSpacerSmall()
            LafyuuText(
                text = "Sign in to continue",
                style = Theme.typography.normalTextRegular,
                color = Theme.color.neutralGrey,
                modifier = Modifier.padding(bottom = Theme.space.huge)
            )
            EmailTextField(
                value = uiState.email,
                onValueChange = { onIntent(LoginUiIntent.EmailChanged(it)) },
                placeholder = "Email",
                errorMessage = uiState.emailError?.asString(),
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerLarge()
            PasswordTextField(
                value = uiState.password,
                onValueChange = { onIntent(LoginUiIntent.PasswordChanged(it)) },
                placeholder = "Password",
                errorMessage = uiState.passwordError?.asString(),
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerLarge()
            DefaultButton(
                caption = "Login",
                onClick = { onIntent(LoginUiIntent.LoginClicked) },
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerExtraLarge()
            OrDivider()
            SocialButton(
                icon = Google,
                caption = "Login with Google",
                onClick = onGoogleSignInClick,
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerExtraLarge()
            LafyuuText(
                text = "Forgot Password?",
                style = Theme.typography.largeLinkBold,
                onClick = onNavigateToForgotPassword
            )
            VerticalSpacerMedium()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                LafyuuText(
                    text = "Don't have an account? ",
                    style = Theme.typography.mediumTextRegular,
                    color = Theme.color.neutralGrey
                )
                LafyuuText(
                    text = "Register",
                    style = Theme.typography.mediumTextBold,
                    onClick = onNavigateToRegister
                )
            }
        }
    }
}

@Preview
@Composable
private fun LoginContentPreview() {
    LafyuuTheme {
        LoginContent(
            uiState = LoginUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
            onGoogleSignInClick = {},
            onNavigateToRegister = {},
            onNavigateToForgotPassword = {}
        )
    }
}