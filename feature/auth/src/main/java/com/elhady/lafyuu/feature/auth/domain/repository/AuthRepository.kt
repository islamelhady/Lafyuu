package com.elhady.lafyuu.feature.auth.domain.repository

import com.elhady.lafyuu.core.common.AppResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): AppResult<Unit>
    suspend fun register(email: String, password: String, firstName: String, lastName: String): AppResult<Unit>
    suspend fun verifyEmail(email: String, otp: String): AppResult<Unit>
    suspend fun googleLogin(idToken: String): AppResult<Unit>
    suspend fun forgotPassword(email: String): AppResult<Unit>
    suspend fun resetPassword(email: String, otp: String, password: String): AppResult<Unit>
    suspend fun resendOtp(email: String): AppResult<Unit>
    suspend fun validateOtp(email: String, otp: String): AppResult<Unit>

    fun isAuthenticated(): Flow<Boolean>
}
