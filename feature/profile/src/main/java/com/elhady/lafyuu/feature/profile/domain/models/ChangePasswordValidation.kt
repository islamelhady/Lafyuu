package com.elhady.lafyuu.feature.profile.domain.models

enum class CurrentPasswordError { Required }

enum class NewPasswordError {
    Required, TooShort, MissingDigit, MissingUppercase, MissingLowercase, MissingSpecialChar, SameAsCurrent
}

enum class ConfirmPasswordError { Required, Mismatch }

data class ChangePasswordValidation(
    val currentPasswordError: CurrentPasswordError? = null,
    val newPasswordError: NewPasswordError? = null,
    val confirmPasswordError: ConfirmPasswordError? = null
) {
    val isValid: Boolean
        get() = currentPasswordError == null && newPasswordError == null && confirmPasswordError == null
}