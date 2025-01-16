package com.elhady.lafyuu.feature.profile.domain.usecase.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.common.session.SessionCleanup
import com.elhady.lafyuu.core.database.repository.FavoritesRepository
import com.elhady.lafyuu.core.datastore.LafyuuDataStore
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.profile.data.remote.ProfileApi
import com.elhady.lafyuu.feature.profile.data.remote.model.UserInfoResponse
import com.elhady.lafyuu.feature.profile.data.repository.ProfileRepositoryImpl
import com.elhady.lafyuu.feature.profile.domain.models.User
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ProfileRepositoryImplTest {

    private val profileApi: ProfileApi = mockk()
    private val dataStore: LafyuuDataStore = mockk(relaxed = true)
    private val favoritesRepository: FavoritesRepository = mockk(relaxed = true)
    private val safeApiCaller: SafeApiCaller = mockk {
        coEvery { call<Any>(any()) } coAnswers {
            AppResult.Success((firstArg() as suspend () -> Any).invoke())
        }
    }
    private val cleanup: SessionCleanup = mockk(relaxed = true)
    private val failingCleanup: SessionCleanup = mockk {
        coEvery { clear() } throws IllegalStateException("boom")
    }
    private val repository =
        ProfileRepositoryImpl(profileApi, safeApiCaller, dataStore, favoritesRepository, setOf(failingCleanup, cleanup))

    @Test
    fun `getUserProfile maps the response`() = runTest {
        coEvery { profileApi.getCurrentUserInfo() } returns UserInfoResponse(
            "1",
            "a@b.com",
            "Islam",
            null
        )

        val user = (repository.getUserProfile() as AppResult.Success).data

        assertEquals(User("1", "a@b.com", "Islam", null), user)
    }

    @Test
    fun `logout clears the session and favorites`() = runTest {
        coEvery { profileApi.logout() } returns Response.success(Unit)

        val result = repository.logout()

        assertTrue(result is AppResult.Success)
        coVerify(exactly = 1) { dataStore.clearSession() }
        coVerify(exactly = 1) { favoritesRepository.clearFavorites() }
    }

    @Test
    fun `logout still clears the session when the server call fails`() = runTest {
        coEvery { profileApi.logout() } throws IOException("offline")

        val result = repository.logout()

        assertTrue(result is AppResult.Success)
        coVerify(exactly = 1) { dataStore.clearSession() }
    }

    @Test
    fun `logout runs every cleanup even if one fails`() = runTest {
        coEvery { profileApi.logout() } returns Response.success(Unit)

        val result = repository.logout()

        assertTrue(result is AppResult.Success)
        coVerify(exactly = 1) { cleanup.clear() }
        coVerify(exactly = 1) { dataStore.clearSession() }
    }
}