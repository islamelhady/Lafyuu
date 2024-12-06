package com.elhady.lafyuu.feature.auth.data

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.datastore.LafyuuDataStore
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.auth.data.remote.AuthApi
import com.elhady.lafyuu.feature.auth.data.remote.model.LoginRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.LoginResponse
import com.elhady.lafyuu.feature.auth.data.remote.model.MobileLoginRequest
import com.elhady.lafyuu.feature.auth.data.repository.AuthRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthRepositoryImplTest {

    private val authApi: AuthApi = mockk()
    private val dataStore: LafyuuDataStore = mockk(relaxed = true)
    private val safeApiCaller: SafeApiCaller = mockk {
        coEvery { call<Any>(any()) } coAnswers {
            AppResult.Success((firstArg() as suspend () -> Any).invoke())
        }
    }
    private val repository = AuthRepositoryImpl(authApi, dataStore, safeApiCaller)

    @Test
    fun `login saves the tokens and returns success`() = runTest {
        coEvery { authApi.login(LoginRequest("a@b.com", "pw")) } returns
                LoginResponse(
                    accessToken = "access",
                    expiresAtUtc = "2026-12-31",
                    refreshToken = "refresh"
                )

        val result = repository.login("a@b.com", "pw")

        assertTrue(result is AppResult.Success)
        coVerify(exactly = 1) {
            dataStore.saveTokens(
                accessToken = "access",
                refreshToken = "refresh"
            )
        }
    }

    @Test
    fun `googleLogin saves the tokens`() = runTest {
        coEvery { authApi.googleLogin(MobileLoginRequest("id-token")) } returns
                LoginResponse(
                    accessToken = "access",
                    expiresAtUtc = "2026-12-31",
                    refreshToken = "refresh"
                )

        val result = repository.googleLogin("id-token")

        assertTrue(result is AppResult.Success)
        coVerify(exactly = 1) {
            dataStore.saveTokens(
                accessToken = "access",
                refreshToken = "refresh"
            )
        }
    }
}