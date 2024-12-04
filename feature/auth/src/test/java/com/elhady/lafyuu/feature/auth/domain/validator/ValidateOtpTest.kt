package com.elhady.lafyuu.feature.auth.domain.validator

import com.elhady.lafyuu.feature.auth.domain.model.ValidationResult
import junit.framework.TestCase.assertEquals
import org.junit.Test

class ValidateOtpTest {
    private val validateOtp = ValidateOtp()

    @Test
    fun `blank otp is required`() =
        assertEquals(ValidationResult.Error.OtpRequired, validateOtp(" "))

    @Test fun `wrong length or non digits is invalid`() {
        assertEquals(ValidationResult.Error.OtpInvalid, validateOtp("123"))
        assertEquals(ValidationResult.Error.OtpInvalid, validateOtp("12345a"))
    }

    @Test fun `six digits is valid`() =
        assertEquals(ValidationResult.Success, validateOtp("123456"))
}