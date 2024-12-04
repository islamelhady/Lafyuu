package com.elhady.lafyuu.feature.auth.presentation.login

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.elhady.lafyuu.core.network.config.NetworkConfig
import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.auth.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlin.coroutines.cancellation.CancellationException

sealed interface GoogleSignInResult {
    data class Success(val idToken: String) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data class Failure(val message: UiText) : GoogleSignInResult
}

class GoogleSignInHelper(private val context: Context) {

    suspend fun getIdToken(): GoogleSignInResult {
        return try {
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(NetworkConfig.GOOGLE_WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
            val credential = CredentialManager.create(context).getCredential(context, request).credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleSignInResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                failure(R.string.google_sign_in_failed)
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (_: NoCredentialException) {
            failure(R.string.google_no_account)
        } catch (e: GetCredentialException) {
            // Configuration problems (Web Client ID / SHA-1) belong in logcat, not in the UI
            Log.e(TAG, "Credential Manager error: ${e.javaClass.simpleName}", e)
            failure(R.string.google_sign_in_failed)
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Invalid Google ID token", e)
            failure(R.string.google_sign_in_failed)
        } catch (e: CancellationException) {
            throw e
        }
    }

    private fun failure(messageRes: Int) = GoogleSignInResult.Failure(UiText.Resource(messageRes))

    private companion object {
        const val TAG = "GoogleSignIn"
    }
}