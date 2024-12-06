package com.elhady.lafyuu.feature.auth.presentation.otp

import androidx.lifecycle.SavedStateHandle
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.feature.auth.domain.usecase.ResendOtpUseCase
import com.elhady.lafyuu.feature.auth.domain.usecase.ValidateOtpUseCase
import com.elhady.lafyuu.feature.auth.domain.validator.ValidateOtp
import com.elhady.lafyuu.feature.auth.presentation.navigation.EMAIL_ARG
import io.mockk.coEvery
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OtpViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val validateOtpUseCase: ValidateOtpUseCase = mockk()
    private val resendOtpUseCase: ResendOtpUseCase = mockk()
    private lateinit var viewModel: OtpViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = OtpViewModel(
            validateOtpUseCase, resendOtpUseCase, ValidateOtp(),
            SavedStateHandle(mapOf(EMAIL_ARG to "test@example.com"))
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `valid otp marks the state as verified`() = runTest {
        coEvery { validateOtpUseCase("test@example.com", "123456") } returns AppResult.Success(Unit)

        viewModel.onIntent(OtpUiIntent.OtpChanged("123456"))
        viewModel.onIntent(OtpUiIntent.VerifyClicked)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isVerified)
    }

    @Test
    fun `otp input keeps digits only and at most 6 characters`() = runTest {
        viewModel.onIntent(OtpUiIntent.OtpChanged("12ab3456789"))

        assertEquals("123456", viewModel.uiState.value.otp)
    }

    @Test
    fun `empty otp shows error`() = runTest {
        viewModel.onIntent(OtpUiIntent.VerifyClicked)

        assertNotNull(viewModel.uiState.value.otpError)
    }
}