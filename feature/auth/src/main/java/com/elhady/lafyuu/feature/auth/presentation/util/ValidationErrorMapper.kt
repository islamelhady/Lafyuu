package com.elhady.lafyuu.feature.auth.presentation.util

import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.auth.R
import com.elhady.lafyuu.feature.auth.domain.model.ValidationResult

fun ValidationResult.toErrorTextOrNull(): UiText? =
    (this as? ValidationResult.Error)?.toErrorText()

private fun ValidationResult.Error.toErrorText(): UiText = UiText.Resource(
    when (this) {
        ValidationResult.Error.EmailRequired -> R.string.email_is_required
        ValidationResult.Error.InvalidEmailFormat -> R.string.invalid_email_format
        ValidationResult.Error.PasswordRequired -> R.string.password_is_required
        ValidationResult.Error.PasswordTooShort -> R.string.password_too_short
        ValidationResult.Error.PasswordMissingDigit -> R.string.password_must_contain_at_least_one_digit
        ValidationResult.Error.PasswordMissingUppercase -> R.string.password_must_contain_at_least_one_uppercase_letter
        ValidationResult.Error.PasswordMissingLowercase -> R.string.password_must_contain_at_least_one_lowercase_letter
        ValidationResult.Error.PasswordMissingSpecialChar -> R.string.password_must_contain_at_least_one_special_character
        ValidationResult.Error.ConfirmPasswordRequired -> R.string.confirm_password_is_required
        ValidationResult.Error.PasswordMismatch -> R.string.passwords_do_not_match
        ValidationResult.Error.NameRequired -> R.string.name_is_required
        ValidationResult.Error.OtpRequired -> R.string.otp_is_required
        ValidationResult.Error.OtpInvalid -> R.string.otp_invalid
    }
)