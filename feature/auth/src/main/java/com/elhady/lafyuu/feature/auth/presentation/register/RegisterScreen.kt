package com.elhady.lafyuu.feature.auth.presentation.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elhady.lafyuu.core.designsystem.R
import com.elhady.lafyuu.core.designsystem.components.button.DefaultButton
import com.elhady.lafyuu.core.designsystem.components.element.LafyuuScaffold
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerExtraLarge
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerLarge
import com.elhady.lafyuu.core.designsystem.components.element.VerticalSpacerSmall
import com.elhady.lafyuu.core.designsystem.components.text.LafyuuText
import com.elhady.lafyuu.core.designsystem.components.textfield.DefaultTextField
import com.elhady.lafyuu.core.designsystem.components.textfield.EmailTextField
import com.elhady.lafyuu.core.designsystem.components.textfield.PasswordTextField
import com.elhady.lafyuu.core.designsystem.theme.LafyuuTheme
import com.elhady.lafyuu.core.designsystem.theme.Theme
import com.elhady.lafyuu.core.ui.text.asString
import com.elhady.lafyuu.feature.auth.presentation.util.CollectSnackbarMessages
import com.elhady.lafyuu.feature.auth.presentation.util.ConsumeOnce

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToEmailVerification: (String) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    CollectSnackbarMessages(viewModel.snackbarMessages, snackbarHostState)

    ConsumeOnce(
        value = uiState.verificationEmail,
        onConsumed = { viewModel.onIntent(RegisterUiIntent.NavigationHandled) },
        onValue = onNavigateToEmailVerification
    )

    RegisterContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onNavigateToLogin = onNavigateToLogin
    )
}

@Composable
private fun RegisterContent(
    uiState: RegisterUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (RegisterUiIntent) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    LafyuuScaffold(snackbarHostState = snackbarHostState) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Theme.space.extraLarge)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painter = painterResource(R.drawable.logo), contentDescription = "Logo")
            VerticalSpacerLarge()
            LafyuuText(
                text = "Let’s Get Started",
                style = Theme.typography.heading4,
                color = Theme.color.neutralDark
            )
            VerticalSpacerSmall()
            LafyuuText(
                text = "Create a new account",
                style = Theme.typography.normalTextRegular,
                color = Theme.color.neutralGrey,
                modifier = Modifier.padding(horizontal = Theme.space.large),
                textAlign = TextAlign.Center
            )
            VerticalSpacerExtraLarge()

            Row(modifier = Modifier.fillMaxWidth()) {
                DefaultTextField(
                    value = uiState.firstName,
                    onValueChange = { onIntent(RegisterUiIntent.FirstNameChanged(it)) },
                    placeholder = "First Name",
                    errorMessage = uiState.firstNameError?.asString(),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(Theme.space.large))
                DefaultTextField(
                    value = uiState.lastName,
                    onValueChange = { onIntent(RegisterUiIntent.LastNameChanged(it)) },
                    placeholder = "Last Name",
                    errorMessage = uiState.lastNameError?.asString(),
                    modifier = Modifier.weight(1f)
                )
            }
            VerticalSpacerLarge()
            EmailTextField(
                value = uiState.email,
                onValueChange = { onIntent(RegisterUiIntent.EmailChanged(it)) },
                placeholder = "Email",
                errorMessage = uiState.emailError?.asString(),
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerLarge()
            PasswordTextField(
                value = uiState.password,
                onValueChange = { onIntent(RegisterUiIntent.PasswordChanged(it)) },
                placeholder = "Password",
                errorMessage = uiState.passwordError?.asString(),
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerLarge()
            PasswordTextField(
                value = uiState.confirmPassword,
                onValueChange = { onIntent(RegisterUiIntent.ConfirmPasswordChanged(it)) },
                placeholder = "Password Again",
                errorMessage = uiState.confirmPasswordError?.asString(),
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerExtraLarge()
            DefaultButton(
                caption = "Sign Up",
                onClick = { onIntent(RegisterUiIntent.RegisterClicked) },
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            VerticalSpacerExtraLarge()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                LafyuuText(text = "Have an account? ")
                LafyuuText(
                    text = "Sign In",
                    onClick = onNavigateToLogin,
                    style = Theme.typography.normalTextBold
                )
            }
        }
    }
}

@Preview
@Composable
private fun RegisterContentPreview() {
    LafyuuTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
            onNavigateToLogin = {}
        )
    }
}
