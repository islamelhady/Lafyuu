package com.elhady.lafyuu.feature.auth.domain.validator

import com.elhady.lafyuu.feature.auth.domain.model.ValidationResult
import javax.inject.Inject

class ValidateConfirmPassword @Inject constructor() {
    operator fun invoke(password: String, confirmPassword: String): ValidationResult = when {
        confirmPassword.isBlank() -> ValidationResult.Error.ConfirmPasswordRequired
        password != confirmPassword -> ValidationResult.Error.PasswordMismatch
        else -> ValidationResult.Success
    }
}
