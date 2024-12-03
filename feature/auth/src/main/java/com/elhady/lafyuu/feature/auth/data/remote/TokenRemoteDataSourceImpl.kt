package com.elhady.lafyuu.feature.auth.data.remote

import com.elhady.lafyuu.core.network.auth.RefreshTokenResult
import com.elhady.lafyuu.core.network.auth.TokenRemoteDataSource
import com.elhady.lafyuu.feature.auth.data.remote.model.RefreshTokenRequest
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class TokenRemoteDataSourceImpl @Inject constructor(
    private val refreshApi: RefreshApi
) : TokenRemoteDataSource {

    override suspend fun refreshToken(refreshToken: String): RefreshTokenResult {
        return try {
            val response = refreshApi.refreshToken(request = RefreshTokenRequest(refreshToken))
            val body = response.body()
            when {
                response.isSuccessful &&
                        body != null &&
                        body.accessToken.isNotBlank() &&
                        body.refreshToken.isNotBlank() ->
                    RefreshTokenResult.Success(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken
                    )

                // Assumption: the backend answers 401 for an invalid refresh token
                !response.isSuccessful && response.code() == 401 -> RefreshTokenResult.Rejected

                // Any other failure is not proof that the session is invalid
                else -> RefreshTokenResult.TemporaryFailure
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            RefreshTokenResult.TemporaryFailure
        }
    }
}
