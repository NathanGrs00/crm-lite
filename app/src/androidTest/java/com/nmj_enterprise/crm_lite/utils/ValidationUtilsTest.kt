package com.nmj_enterprise.crm_lite.utils

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ValidationUtilsTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
    }

    @Test fun validateName_valid() = assertTrue(ValidationUtils.validateName(context, "John"))
    @Test fun validateName_empty() = assertFalse(ValidationUtils.validateName(context, ""))
    @Test fun validateName_tooLong() = assertFalse(ValidationUtils.validateName(context, "A".repeat(31)))

    @Test fun validatePhone_valid() = assertTrue(ValidationUtils.validatePhone(context, "0612345678"))
    @Test fun validatePhone_empty() = assertFalse(ValidationUtils.validatePhone(context, ""))
    @Test fun validatePhone_letters() = assertFalse(ValidationUtils.validatePhone(context, "06AB345678"))
    @Test fun validatePhone_tooLong() = assertFalse(ValidationUtils.validatePhone(context, "1".repeat(16)))

    @Test fun validateEmail_valid() = assertTrue(ValidationUtils.validateEmail(context, "user@example.com"))
    @Test fun validateEmail_empty() = assertFalse(ValidationUtils.validateEmail(context, ""))
    @Test fun validateEmail_invalidFormat() = assertFalse(ValidationUtils.validateEmail(context, "user@@mail"))
    @Test fun validateEmail_tooLong() = assertFalse(ValidationUtils.validateEmail(context, "a".repeat(51) + "@x.com"))

    @Test fun validatePassword_valid() = assertTrue(ValidationUtils.validatePassword(context, "secret123", false))
    @Test fun validatePassword_emptyButEditMode() = assertTrue(ValidationUtils.validatePassword(context, "", true))
    @Test fun validatePassword_emptyAndNotEditMode() = assertFalse(ValidationUtils.validatePassword(context, "", false))
    @Test fun validatePassword_tooShort() = assertFalse(ValidationUtils.validatePassword(context, "123", false))

    @Test fun validateWebsite_valid() = assertTrue(ValidationUtils.validateWebsite(context, "https://google.com"))
    @Test fun validateWebsite_invalid() = assertFalse(ValidationUtils.validateWebsite(context, "google"))

    @Test fun validateAddress_valid() = assertTrue(ValidationUtils.validateAddress(context, "Main Street 1"))
    @Test fun validateAddress_empty() = assertFalse(ValidationUtils.validateAddress(context, ""))
    @Test fun validateAddress_tooLong() = assertFalse(ValidationUtils.validateAddress(context, "A".repeat(51)))

    @Test fun validateHouseNumber_valid() = assertTrue(ValidationUtils.validateHouseNumber(context, "123"))
    @Test fun validateHouseNumber_empty() = assertFalse(ValidationUtils.validateHouseNumber(context, ""))
    @Test fun validateHouseNumber_tooLong() = assertFalse(ValidationUtils.validateHouseNumber(context, "1".repeat(7)))

    @Test fun validatePostalCode_valid() = assertTrue(ValidationUtils.validatePostalCode(context, "1234 AB"))
    @Test fun validatePostalCode_empty() = assertFalse(ValidationUtils.validatePostalCode(context, ""))
    @Test fun validatePostalCode_tooLong() = assertFalse(ValidationUtils.validatePostalCode(context, "1".repeat(11)))

    @Test fun validatePlace_valid() = assertTrue(ValidationUtils.validatePlace(context, "Amsterdam"))
    @Test fun validatePlace_empty() = assertFalse(ValidationUtils.validatePlace(context, ""))
    @Test fun validatePlace_tooLong() = assertFalse(ValidationUtils.validatePlace(context, "A".repeat(31)))

    @Test fun validateCountry_valid() = assertTrue(ValidationUtils.validateCountry(context, "Nederland"))
    @Test fun validateCountry_empty() = assertFalse(ValidationUtils.validateCountry(context, ""))
    @Test fun validateCountry_tooLong() = assertFalse(ValidationUtils.validateCountry(context, "A".repeat(31)))
    @Test fun validateCountry_withDigits() = assertFalse(ValidationUtils.validateCountry(context, "NL123"))

    @Test fun validateIban_valid() = assertTrue(ValidationUtils.validateIban(context, "NL91ABNA0417164300"))
    @Test fun validateIban_empty() = assertFalse(ValidationUtils.validateIban(context, ""))
    @Test fun validateIban_tooLong() = assertFalse(ValidationUtils.validateIban(context, "A".repeat(35)))
    @Test fun validateIban_invalidFormat() = assertFalse(ValidationUtils.validateIban(context, "123456"))

    @Test fun validateBtw_valid() = assertTrue(ValidationUtils.validateBtw(context, "123456789B01"))
    @Test fun validateBtw_empty() = assertFalse(ValidationUtils.validateBtw(context, ""))
    @Test fun validateBtw_tooLong() = assertFalse(ValidationUtils.validateBtw(context, "1".repeat(16)))

    @Test fun validateUserKvK_valid() = assertTrue(ValidationUtils.validateUserKvK(context, "12345678"))
    @Test fun validateUserKvK_empty() = assertFalse(ValidationUtils.validateUserKvK(context, ""))
    @Test fun validateUserKvK_tooLong() = assertFalse(ValidationUtils.validateUserKvK(context, "1".repeat(16)))
    @Test fun validateUserKvK_hasLetters() = assertFalse(ValidationUtils.validateUserKvK(context, "1234ABCD"))
}
