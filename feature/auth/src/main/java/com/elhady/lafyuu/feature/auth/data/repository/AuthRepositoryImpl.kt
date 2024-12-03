package com.elhady.lafyuu.feature.auth.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.datastore.LafyuuDataStore
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.auth.data.remote.AuthApi
import com.elhady.lafyuu.feature.auth.data.remote.model.ForgotPasswordRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.LoginRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.MobileLoginRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.RegisterRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.ResendOtpRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.ResetPasswordRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.ValidateOtpRequest
import com.elhady.lafyuu.feature.auth.data.remote.model.VerifyEmailRequest
import com.elhady.lafyuu.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val dataStore: LafyuuDataStore,
    private val safeApiCaller: SafeApiCaller,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AppResult<Unit> {
        return safeApiCaller.call {
            val response = authApi.login(LoginRequest(email, password))
            saveSession(response.accessToken, response.refreshToken)
        }
    }

    override suspend fun googleLogin(idToken: String): AppResult<Unit> {
        return safeApiCaller.call {
            val response = authApi.googleLogin(request = MobileLoginRequest(idToken))
            saveSession(response.accessToken, response.refreshToken)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String
    ): AppResult<Unit> {
        return safeApiCaller.call {
            authApi.register(
                request = RegisterRequest(
                    email,
                    password,
                    firstName,
                    lastName
                )
            )
        }
    }

    override suspend fun verifyEmail(email: String, otp: String): AppResult<Unit> {
        return safeApiCaller.call { authApi.verifyEmail(request = VerifyEmailRequest(email, otp)) }
    }

    override suspend fun forgotPassword(email: String): AppResult<Unit> {
        return safeApiCaller.call { authApi.forgotPassword(request = ForgotPasswordRequest(email)) }
    }

    override suspend fun resetPassword(email: String, otp: String, password: String): AppResult<Unit> {
        return safeApiCaller.call { authApi.resetPassword(request = ResetPasswordRequest(email, otp, newPassword =  password)) }
    }

    override suspend fun resendOtp(email: String): AppResult<Unit> {
        return safeApiCaller.call { authApi.resendOtp(request = ResendOtpRequest(email)) }
    }

    override suspend fun validateOtp(email: String, otp: String): AppResult<Unit> {
        return safeApiCaller.call { authApi.validateOtp(request = ValidateOtpRequest(email, otp)) }
    }

    override fun isAuthenticated(): Flow<Boolean> = dataStore.accessToken.map { !it.isNullOrBlank() }

    private suspend fun saveSession(accessToken: String, refreshToken: String) {
        dataStore.saveTokens(accessToken = accessToken, refreshToken = refreshToken)
    }
}
