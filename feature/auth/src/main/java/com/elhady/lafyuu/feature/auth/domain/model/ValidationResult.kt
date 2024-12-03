package com.elhady.lafyuu.feature.auth.domain.model

sealed interface ValidationResult {
    data object Success : ValidationResult
    sealed interface Error : ValidationResult {
        data object EmailRequired : Error
        data object InvalidEmailFormat : Error
        data object PasswordRequired : Error
        data object PasswordTooShort : Error
        data object PasswordMissingDigit : Error
        data object PasswordMissingUppercase : Error
        data object PasswordMissingLowercase : Error
        data object PasswordMissingSpecialChar : Error
        data object ConfirmPasswordRequired : Error
        data object PasswordMismatch : Error
        data object NameRequired : Error
        data object OtpRequired : Error
        data object OtpInvalid : Error
    }
}