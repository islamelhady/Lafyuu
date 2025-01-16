package com.elhady.lafyuu.feature.auth.domain.validator

import com.elhady.lafyuu.core.common.validation.PasswordPolicy
import com.elhady.lafyuu.core.common.validation.PasswordViolation
import com.elhady.lafyuu.feature.auth.domain.model.ValidationResult
import javax.inject.Inject

class ValidatePassword @Inject constructor() {
    operator fun invoke(password: String): ValidationResult = when (PasswordPolicy.firstViolation(password)) {
        null -> ValidationResult.Success
        PasswordViolation.Blank -> ValidationResult.Error.PasswordRequired
        PasswordViolation.TooShort -> ValidationResult.Error.PasswordTooShort
        PasswordViolation.MissingDigit -> ValidationResult.Error.PasswordMissingDigit
        PasswordViolation.MissingUppercase -> ValidationResult.Error.PasswordMissingUppercase
        PasswordViolation.MissingLowercase -> ValidationResult.Error.PasswordMissingLowercase
        PasswordViolation.MissingSpecialChar -> ValidationResult.Error.PasswordMissingSpecialChar
    }
}
