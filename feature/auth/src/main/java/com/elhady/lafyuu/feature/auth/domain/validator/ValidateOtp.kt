package com.elhady.lafyuu.feature.auth.domain.validator

import com.elhady.lafyuu.feature.auth.domain.model.ValidationResult
import javax.inject.Inject

class ValidateOtp @Inject constructor() {
    operator fun invoke(otp: String): ValidationResult = when {
        otp.isBlank() -> ValidationResult.Error.OtpRequired
        otp.length != OTP_LENGTH || !otp.all { it.isDigit() } -> ValidationResult.Error.OtpInvalid
        else -> ValidationResult.Success
    }

    companion object {
        const val OTP_LENGTH = 6
    }
}
