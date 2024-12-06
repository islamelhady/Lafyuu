package com.elhady.lafyuu.feature.auth.presentation.reset_password

import androidx.lifecycle.SavedStateHandle
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.feature.auth.domain.usecase.ResendOtpUseCase
import com.elhady.lafyuu.feature.auth.domain.usecase.ResetPasswordUseCase
import com.elhady.lafyuu.feature.auth.domain.usecase.VerifyEmailUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateConfirmPassword
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateOtp
import com.elhady.lafyuu.feature.auth.domain.validator.ValidatePassword
import com.elhady.lafyuu.feature.auth.presentation.email_verification.EmailVerificationViewModel
import com.elhady.lafyuu.feature.auth.presentation.email_verification.RESEND_COOLDOWN_SECONDS
import com.elhady.lafyuu.feature.auth.presentation.navigation.EMAIL_ARG
import com.elhady.lafyuu.feature.auth.presentation.navigation.OTP_ARG
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
class ResetPasswordViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val resetPasswordUseCase: ResetPasswordUseCase = mockk()
    private val resendOtpUseCase: ResendOtpUseCase = mockk()
    private val verifyEmailUseCase: VerifyEmailUseCase = mockk()

    private lateinit var viewModel: ResetPasswordViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ResetPasswordViewModel(resetPasswordUseCase, ValidatePassword(), ValidateConfirmPassword(),
            SavedStateHandle(mapOf(EMAIL_ARG to "test@example.com", OTP_ARG to "123456"))
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reset password with valid inputs triggers success`() = runTest {
        coEvery { resetPasswordUseCase("test@example.com", "123456", "Password123!") } returns AppResult.Success(Unit)

        viewModel.onIntent(ResetPasswordUiIntent.NewPasswordChanged("Password123!"))
        viewModel.onIntent(ResetPasswordUiIntent.ConfirmPasswordChanged("Password123!"))
        viewModel.onIntent(ResetPasswordUiIntent.ResetClicked)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(null, state.isPasswordReset)
    }

    @Test
    fun `reset password with invalid password shows error`() = runTest {
        viewModel.onIntent(ResetPasswordUiIntent.NewPasswordChanged("weak"))
        viewModel.onIntent(ResetPasswordUiIntent.ConfirmPasswordChanged("weak"))
        viewModel.onIntent(ResetPasswordUiIntent.ResetClicked)

        val state = viewModel.uiState.value
        assertNotNull(state.newPasswordError)
    }

    @Test
    fun `resend becomes enabled after the cooldown`() = runTest {
        val viewModel = EmailVerificationViewModel(
            verifyEmailUseCase, resendOtpUseCase, ValidateOtp(),
            SavedStateHandle(mapOf(EMAIL_ARG to "test@example.com"))
        )
        advanceTimeBy(1_000L)
        assertFalse(viewModel.uiState.value.isResendEnabled)

        advanceTimeBy(RESEND_COOLDOWN_SECONDS * 1_000L)
        assertTrue(viewModel.uiState.value.isResendEnabled)
    }
}
