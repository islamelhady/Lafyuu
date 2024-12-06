package com.elhady.lafyuu.feature.auth.presentation.login

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.designsystem.components.element.AlertType
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.auth.domain.usecase.GoogleLoginUseCase
import com.elhady.lafyuu.feature.auth.domain.usecase.LoginUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateEmail
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateLoginPassword
import com.elhady.lafyuu.feature.auth.presentation.util.SnackbarMessage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val loginUseCase: LoginUseCase = mockk()
    private val googleLoginUseCase: GoogleLoginUseCase = mockk()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel(loginUseCase, googleLoginUseCase, ValidateEmail(), ValidateLoginPassword())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillForm(email: String = "test@example.com", password: String = "Password123!") {
        viewModel.onIntent(LoginUiIntent.EmailChanged(email))
        viewModel.onIntent(LoginUiIntent.PasswordChanged(password))
    }

    @Test
    fun `valid login sets isLoggedIn and stops loading`() = runTest {
        coEvery { loginUseCase("test@example.com", "Password123!") } returns AppResult.Success(Unit)

        fillForm()
        viewModel.onIntent(LoginUiIntent.LoginClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun `NavigationHandled clears isLoggedIn`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns AppResult.Success(Unit)

        fillForm()
        viewModel.onIntent(LoginUiIntent.LoginClicked)
        advanceUntilIdle()
        viewModel.onIntent(LoginUiIntent.NavigationHandled)

        assertFalse(viewModel.uiState.value.isLoggedIn)
    }

    @Test
    fun `invalid email shows error and does not call the use case`() = runTest {
        fillForm(email = "invalid-email")
        viewModel.onIntent(LoginUiIntent.LoginClicked)
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.emailError)
        coVerify(exactly = 0) { loginUseCase(any(), any()) }
    }

    @Test
    fun `failed login emits an error snackbar and does not log in`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns AppResult.Failure(AppError.Validation("Wrong credentials"))
        val messages = mutableListOf<SnackbarMessage>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.snackbarMessages.toList(messages)
        }

        fillForm()
        viewModel.onIntent(LoginUiIntent.LoginClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoggedIn)
        assertEquals(AlertType.Error, messages.single().type)
        assertEquals(UiText.Dynamic("Wrong credentials"), messages.single().message)
    }

    @Test
    fun `google id token logs in`() = runTest {
        coEvery { googleLoginUseCase("token") } returns AppResult.Success(Unit)

        viewModel.onIntent(LoginUiIntent.GoogleIdTokenReceived("token"))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isLoggedIn)
    }
}