package com.elhady.lafyuu.feature.profile.domain.usecase.presentation

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.profile.domain.usecase.ChangePasswordUseCase
import com.elhady.lafyuu.feature.profile.domain.usecase.ValidateChangePassword
import com.elhady.lafyuu.feature.profile.presentation.ChangePasswordUiEffect
import com.elhady.lafyuu.feature.profile.presentation.ChangePasswordUiIntent
import com.elhady.lafyuu.feature.profile.presentation.ChangePasswordViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// presentation/ChangePasswordViewModelTest.kt
@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val changePassword: ChangePasswordUseCase = mockk()
    private lateinit var viewModel: ChangePasswordViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ChangePasswordViewModel(changePassword, ValidateChangePassword())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillForm(current: String = "OldPass123!", new: String = "NewPass123!", confirm: String = "NewPass123!") {
        viewModel.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged(current))
        viewModel.onIntent(ChangePasswordUiIntent.NewPasswordChanged(new))
        viewModel.onIntent(ChangePasswordUiIntent.ConfirmNewPasswordChanged(confirm))
    }

    @Test
    fun `each field gets its own error`() = runTest {
        fillForm(current = "", new = "weak", confirm = "")
        viewModel.onIntent(ChangePasswordUiIntent.SubmitClicked)

        val state = viewModel.uiState.value
        assertNotNull(state.currentPasswordError)
        assertNotNull(state.newPasswordError)
        assertNotNull(state.confirmPasswordError)
        assertNotEquals(state.currentPasswordError, state.newPasswordError)
        coVerify(exactly = 0) { changePassword(any(), any(), any()) }
    }

    @Test
    fun `editing a field clears only its error`() = runTest {
        fillForm(current = "", new = "weak", confirm = "")
        viewModel.onIntent(ChangePasswordUiIntent.SubmitClicked)

        viewModel.onIntent(ChangePasswordUiIntent.CurrentPasswordChanged("x"))

        assertNull(viewModel.uiState.value.currentPasswordError)
        assertNotNull(viewModel.uiState.value.newPasswordError)
    }

    @Test
    fun `valid submit marks the password as changed`() = runTest {
        coEvery { changePassword("OldPass123!", "NewPass123!", "NewPass123!") } returns AppResult.Success(Unit)

        fillForm()
        viewModel.onIntent(ChangePasswordUiIntent.SubmitClicked)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isPasswordChanged)
        viewModel.onIntent(ChangePasswordUiIntent.NavigationHandled)
        assertFalse(viewModel.uiState.value.isPasswordChanged)
    }

    @Test
    fun `server failure emits an error snackbar`() = runTest {
        coEvery { changePassword(any(), any(), any()) } returns AppResult.Failure(AppError.Validation("Wrong password"))
        val effects = mutableListOf<ChangePasswordUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }

        fillForm()
        viewModel.onIntent(ChangePasswordUiIntent.SubmitClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isPasswordChanged)
        assertEquals(
            listOf<ChangePasswordUiEffect>(ChangePasswordUiEffect.ShowSnackbar(UiText.Dynamic("Wrong password"))),
            effects
        )
    }

    @Test
    fun `double tap on save sends one request`() = runTest {
        coEvery { changePassword(any(), any(), any()) } coAnswers {
            delay(1_000)
            AppResult.Success(Unit)
        }

        fillForm()
        viewModel.onIntent(ChangePasswordUiIntent.SubmitClicked)
        viewModel.onIntent(ChangePasswordUiIntent.SubmitClicked)
        advanceUntilIdle()

        coVerify(exactly = 1) { changePassword(any(), any(), any()) }
    }
}