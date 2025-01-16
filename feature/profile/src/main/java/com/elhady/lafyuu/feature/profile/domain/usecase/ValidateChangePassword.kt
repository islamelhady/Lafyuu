package com.elhady.lafyuu.feature.profile.domain.usecase

import com.elhady.lafyuu.core.common.validation.PasswordPolicy
import com.elhady.lafyuu.core.common.validation.PasswordViolation
import com.elhady.lafyuu.feature.profile.domain.models.ChangePasswordValidation
import com.elhady.lafyuu.feature.profile.domain.models.ConfirmPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.CurrentPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.NewPasswordError
import javax.inject.Inject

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

    private fun validateNewPassword(currentPassword: String, newPassword: String): NewPasswordError? =
        when (PasswordPolicy.firstViolation(newPassword)) {
            PasswordViolation.Blank -> NewPasswordError.Required
            PasswordViolation.TooShort -> NewPasswordError.TooShort
            PasswordViolation.MissingDigit -> NewPasswordError.MissingDigit
            PasswordViolation.MissingUppercase -> NewPasswordError.MissingUppercase
            PasswordViolation.MissingLowercase -> NewPasswordError.MissingLowercase
            PasswordViolation.MissingSpecialChar -> NewPasswordError.MissingSpecialChar
            null -> if (newPassword == currentPassword) NewPasswordError.SameAsCurrent else null
        }
}