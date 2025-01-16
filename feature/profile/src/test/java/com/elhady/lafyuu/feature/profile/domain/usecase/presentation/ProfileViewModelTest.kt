package com.elhady.lafyuu.feature.profile.domain.usecase.presentation

import androidx.lifecycle.SavedStateHandle
import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.result.AppError
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.profile.domain.models.User
import com.elhady.lafyuu.feature.profile.domain.usecase.GetUserProfileUseCase
import com.elhady.lafyuu.feature.profile.domain.usecase.LogoutUseCase
import com.elhady.lafyuu.feature.profile.presentation.ProfileUiEffect
import com.elhady.lafyuu.feature.profile.presentation.ProfileUiIntent
import com.elhady.lafyuu.feature.profile.presentation.ProfileViewModel
import com.elhady.lafyuu.feature.profile.presentation.model.UserUiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getUserProfile: GetUserProfileUseCase = mockk()
    private val logout: LogoutUseCase = mockk()

    private val user = User("1", "a@b.com", "Islam", null)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) =
        ProfileViewModel(getUserProfile, logout, handle)

    private fun TestScope.collectEffects(viewModel: ProfileViewModel): List<ProfileUiEffect> {
        val effects = mutableListOf<ProfileUiEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiEffect.toList(effects)
        }
        return effects
    }

    @Test
    fun `init loads the profile`() = runTest {
        coEvery { getUserProfile() } returns AppResult.Success(user)

        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(UserUiModel("Islam", "a@b.com", null), viewModel.uiState.value.user)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `failure sets the error and retry loads again`() = runTest {
        coEvery { getUserProfile() } returnsMany listOf(
            AppResult.Failure(AppError.Validation("Network error")),
            AppResult.Success(user)
        )

        val viewModel = viewModel()
        advanceUntilIdle()
        assertEquals(UiText.Dynamic("Network error"), viewModel.uiState.value.error)

        viewModel.onIntent(ProfileUiIntent.RetryClicked)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertNotNull(viewModel.uiState.value.user)
    }

    @Test
    fun `logout needs confirmation and can be dismissed`() = runTest {
        coEvery { getUserProfile() } returns AppResult.Success(user)
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onIntent(ProfileUiIntent.LogoutClicked)
        assertTrue(viewModel.uiState.value.showLogoutConfirmation)

        viewModel.onIntent(ProfileUiIntent.LogoutDismissed)
        assertFalse(viewModel.uiState.value.showLogoutConfirmation)
        coVerify(exactly = 0) { logout() }
    }

    @Test
    fun `confirmed logout calls the use case once and stops the spinner`() = runTest {
        coEvery { getUserProfile() } returns AppResult.Success(user)
        coEvery { logout() } coAnswers {
            delay(1_000)
            AppResult.Success(Unit)
        }
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onIntent(ProfileUiIntent.LogoutClicked)
        viewModel.onIntent(ProfileUiIntent.LogoutConfirmed)
        runCurrent()
        viewModel.onIntent(ProfileUiIntent.LogoutConfirmed) // second tap while logging out
        advanceUntilIdle()

        coVerify(exactly = 1) { logout() }
        assertFalse(viewModel.uiState.value.isLoggingOut)
        assertFalse(viewModel.uiState.value.showLogoutConfirmation)
    }


    @Test
    fun `failed logout shows a snackbar and stays on the screen`() = runTest {
        coEvery { getUserProfile() } returns AppResult.Success(user)
        coEvery { logout() } returns AppResult.Failure(AppError.Unknown)
        val viewModel = viewModel()
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.onIntent(ProfileUiIntent.LogoutConfirmed)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoggingOut)
        assertTrue(effects.single() is ProfileUiEffect.ShowSnackbar)
    }
}