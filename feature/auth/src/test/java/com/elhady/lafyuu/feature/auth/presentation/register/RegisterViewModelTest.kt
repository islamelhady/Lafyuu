package com.elhady.lafyuu.feature.auth.presentation.register

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.feature.auth.domain.usecase.RegisterUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateConfirmPassword
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateEmail
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateName
import com.elhady.lafyuu.feature.auth.domain.validator.ValidatePassword
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val registerUseCase: RegisterUseCase = mockk()
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = RegisterViewModel(
            registerUseCase, ValidateName(), ValidateEmail(), ValidatePassword(), ValidateConfirmPassword()
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillForm(confirm: String = "Password123!") = with(viewModel) {
        onIntent(RegisterUiIntent.FirstNameChanged("John"))
        onIntent(RegisterUiIntent.LastNameChanged("Doe"))
        onIntent(RegisterUiIntent.EmailChanged("test@example.com"))
        onIntent(RegisterUiIntent.PasswordChanged("Password123!"))
        onIntent(RegisterUiIntent.ConfirmPasswordChanged(confirm))
    }

    @Test
    fun `valid registration requests navigation to email verification`() = runTest {
        coEvery { registerUseCase("test@example.com", "Password123!", "John", "Doe") } returns AppResult.Success(Unit)

        fillForm()
        viewModel.onIntent(RegisterUiIntent.RegisterClicked)
        advanceUntilIdle()

        assertEquals("test@example.com", viewModel.uiState.value.verificationEmail)
        viewModel.onIntent(RegisterUiIntent.NavigationHandled)
        assertNull(viewModel.uiState.value.verificationEmail)
    }

    @Test
    fun `empty first name shows error`() = runTest {
        fillForm()
        viewModel.onIntent(RegisterUiIntent.FirstNameChanged(""))
        viewModel.onIntent(RegisterUiIntent.RegisterClicked)

        assertNotNull(viewModel.uiState.value.firstNameError)
    }

    @Test
    fun `mismatched confirmation shows confirm error without calling the use case`() = runTest {
        fillForm(confirm = "Different123!")
        viewModel.onIntent(RegisterUiIntent.RegisterClicked)
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.confirmPasswordError)
        coVerify(exactly = 0) { registerUseCase(any(), any(), any(), any()) }
    }
}