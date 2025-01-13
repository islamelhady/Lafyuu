package com.elhady.lafyuu.feature.profile.presentation

import com.elhady.lafyuu.core.ui.text.UiText
import com.elhady.lafyuu.feature.profile.R
import com.elhady.lafyuu.feature.profile.domain.models.ConfirmPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.CurrentPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.NewPasswordError

fun CurrentPasswordError.toErrorText(): UiText = UiText.Resource(
    when (this) {
        CurrentPasswordError.Required -> R.string.change_password_current_required
    }
)

fun NewPasswordError.toErrorText(): UiText = UiText.Resource(
    when (this) {
        NewPasswordError.Required -> R.string.change_password_new_required
        NewPasswordError.TooShort -> R.string.change_password_too_short
        NewPasswordError.MissingDigit -> R.string.change_password_missing_digit
        NewPasswordError.MissingUppercase -> R.string.change_password_missing_uppercase
        NewPasswordError.MissingLowercase -> R.string.change_password_missing_lowercase
        NewPasswordError.MissingSpecialChar -> R.string.change_password_missing_special
        NewPasswordError.SameAsCurrent -> R.string.change_password_same_as_current
    }
)

fun ConfirmPasswordError.toErrorText(): UiText = UiText.Resource(
    when (this) {
        ConfirmPasswordError.Required -> R.string.change_password_confirm_required
        ConfirmPasswordError.Mismatch -> R.string.new_passwords_do_not_match
    }
)