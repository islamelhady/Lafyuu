package com.elhady.lafyuu.feature.profile.data.repository

import com.elhady.lafyuu.core.common.AppResult
import com.elhady.lafyuu.core.database.repository.FavoritesRepository
import com.elhady.lafyuu.core.datastore.LafyuuDataStore
import com.elhady.lafyuu.core.network.error.SafeApiCaller
import com.elhady.lafyuu.feature.profile.data.mapper.toDomain
import com.elhady.lafyuu.feature.profile.data.remote.ProfileApi
import com.elhady.lafyuu.feature.profile.data.remote.model.ChangePasswordRequest
import com.elhady.lafyuu.feature.profile.domain.models.User
import com.elhady.lafyuu.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.util.concurrent.CancellationException
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi,
    private val safeApiCaller: SafeApiCaller,
    private val dataStore: LafyuuDataStore,
    private val favoritesRepository: FavoritesRepository
) : ProfileRepository {

    override suspend fun getUserProfile(): AppResult<User> =
        safeApiCaller.call { profileApi.getCurrentUserInfo().toDomain() }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): AppResult<Unit> =
        safeApiCaller.call {
            profileApi.changePassword(
                ChangePasswordRequest(
                    currentPassword = currentPassword,
                    newPassword = newPassword,
                    confirmNewPassword = confirmNewPassword
                )
            )
        }

    /**
     * The server call is best effort (offline or an expired token must not block logging out).
     * The local session is always cleared, even if this coroutine is cancelled meanwhile.
     */
    override suspend fun logout(): AppResult<Unit> {
        try {
            profileApi.logout()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // ignored on purpose, see above
        }
        return withContext(NonCancellable) {
            safeApiCaller.call {
                dataStore.clearSession()
                favoritesRepository.clearFavorites()
            }
        }
    }
}
