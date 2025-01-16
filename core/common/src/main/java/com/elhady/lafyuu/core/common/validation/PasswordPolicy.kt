package com.elhady.lafyuu.core.common.validation

enum class PasswordViolation {
    Blank, TooShort, MissingDigit, MissingUppercase, MissingLowercase, MissingSpecialChar
}

/** Single source of truth for the password rules (used by auth and profile). */
object PasswordPolicy {
    const val MIN_LENGTH = 8

    fun firstViolation(password: String): PasswordViolation? = when {
        password.isBlank() -> PasswordViolation.Blank
        password.length < MIN_LENGTH -> PasswordViolation.TooShort
        !password.any { it.isDigit() } -> PasswordViolation.MissingDigit
        !password.any { it.isUpperCase() } -> PasswordViolation.MissingUppercase
        !password.any { it.isLowerCase() } -> PasswordViolation.MissingLowercase
        !password.any { !it.isLetterOrDigit() } -> PasswordViolation.MissingSpecialChar
        else -> null
    }
}