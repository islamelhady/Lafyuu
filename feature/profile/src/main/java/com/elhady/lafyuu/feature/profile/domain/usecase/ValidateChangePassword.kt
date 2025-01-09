package com.elhady.lafyuu.feature.profile.domain.usecase

import com.elhady.lafyuu.feature.profile.domain.models.ChangePasswordValidation
import com.elhady.lafyuu.feature.profile.domain.models.ConfirmPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.CurrentPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.NewPasswordError
import javax.inject.Inject

/**
 * The password policy mirrors feature:auth (features cannot depend on each other),
 * so keep both in sync when the policy changes.
 */
class ValidateChangePassword @Inject constructor() {

    operator fun invoke(
        currentPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): ChangePasswordValidation = ChangePasswordValidation(
        currentPasswordError = if (currentPassword.isBlank()) CurrentPasswordError.Required else null,
        newPasswordError = validateNewPassword(currentPassword, newPassword),
        confirmPasswordError = when {
            confirmNewPassword.isBlank() -> ConfirmPasswordError.Required
            confirmNewPassword != newPassword -> ConfirmPasswordError.Mismatch
            else -> null
        }
    )

    private fun validateNewPassword(currentPassword: String, newPassword: String): NewPasswordError? = when {
        newPassword.isBlank() -> NewPasswordError.Required
        newPassword.length < MIN_LENGTH -> NewPasswordError.TooShort
        !newPassword.any { it.isDigit() } -> NewPasswordError.MissingDigit
        !newPassword.any { it.isUpperCase() } -> NewPasswordError.MissingUppercase
        !newPassword.any { it.isLowerCase() } -> NewPasswordError.MissingLowercase
        !newPassword.any { !it.isLetterOrDigit() } -> NewPasswordError.MissingSpecialChar
        newPassword == currentPassword -> NewPasswordError.SameAsCurrent
        else -> null
    }

    companion object {
        const val MIN_LENGTH = 8
    }
}