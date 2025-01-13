package com.elhady.lafyuu.feature.profile.domain.usecase

import com.elhady.lafyuu.feature.profile.domain.models.ConfirmPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.CurrentPasswordError
import com.elhady.lafyuu.feature.profile.domain.models.NewPasswordError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateChangePasswordTest {

    private val validate = ValidateChangePassword()

    @Test
    fun `valid input passes`() {
        assertTrue(validate("Old123!x", "NewPass123!", "NewPass123!").isValid)
    }

    @Test
    fun `blank fields are required`() {
        val result = validate("", "", "")

        assertEquals(CurrentPasswordError.Required, result.currentPasswordError)
        assertEquals(NewPasswordError.Required, result.newPasswordError)
        assertEquals(ConfirmPasswordError.Required, result.confirmPasswordError)
    }

    @Test
    fun `new password policy is enforced in order`() {
        assertEquals(NewPasswordError.TooShort, validate("old", "Ab1!", "Ab1!").newPasswordError)
        assertEquals(NewPasswordError.MissingDigit, validate("old", "Password!", "Password!").newPasswordError)
        assertEquals(NewPasswordError.MissingUppercase, validate("old", "password1!", "password1!").newPasswordError)
        assertEquals(NewPasswordError.MissingLowercase, validate("old", "PASSWORD1!", "PASSWORD1!").newPasswordError)
        assertEquals(NewPasswordError.MissingSpecialChar, validate("old", "Password12", "Password12").newPasswordError)
    }

    @Test
    fun `new password must differ from the current one`() {
        val result = validate("Password123!", "Password123!", "Password123!")

        assertEquals(NewPasswordError.SameAsCurrent, result.newPasswordError)
    }

    @Test
    fun `mismatched confirmation is reported`() {
        val result = validate("old", "NewPass123!", "Different123!")

        assertEquals(ConfirmPasswordError.Mismatch, result.confirmPasswordError)
    }
}