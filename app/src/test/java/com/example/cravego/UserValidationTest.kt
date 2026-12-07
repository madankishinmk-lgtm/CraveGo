package com.example.cravego

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserValidationTest {

    @Test
    fun testPasswordMatching() {
        val pass1 = "password123"
        val pass2 = "password123"
        val pass3 = "differentPass"

        assertTrue("Matching passwords should evaluate to true", pass1 == pass2)
        assertFalse("Different passwords should evaluate to false", pass1 == pass3)
    }

    @Test
    fun testPasswordMinimumLength() {
        val validPass = "123456"
        val invalidPass = "12345"

        assertTrue("Password length >= 6 should be valid", validPass.length >= 6)
        assertFalse("Password length < 6 should be invalid", invalidPass.length >= 6)
    }

    @Test
    fun testEmailBasicValidation() {
        val validEmail = "student@cravego.com"
        val invalidEmail = "invalid-email-without-at-symbol"

        assertTrue("Email containing '@' and '.' should pass basic validation", validEmail.contains("@") && validEmail.contains("."))
        assertFalse("Email missing '@' should fail validation", invalidEmail.contains("@") && invalidEmail.contains("."))
    }
}
