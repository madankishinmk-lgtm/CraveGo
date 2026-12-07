package com.example.cravego

import com.example.cravego.util.PasswordUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordUtilsTest {

    @Test
    fun testPBKDF2PasswordHashingAndVerification() {
        val password = "studentPassword123"
        val hashedPassword = PasswordUtils.hashPassword(password)

        // Verify format
        assertTrue("Hash should start with pbkdf2 prefix", hashedPassword.startsWith("pbkdf2:10000:"))

        // Verify correct password returns true
        assertTrue("Correct password verification failed", PasswordUtils.verifyPassword(password, hashedPassword))

        // Verify wrong password returns false
        assertFalse("Wrong password verification should fail", PasswordUtils.verifyPassword("wrongPassword", hashedPassword))
    }

    @Test
    fun testLegacySha256BackwardCompatibility() {
        val rawPassword = "password123"
        // Legacy plain SHA-256 hash of "password123"
        val legacySha256Hash = "ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f"

        assertTrue(
            "Legacy SHA-256 password verification failed",
            PasswordUtils.verifyPassword(rawPassword, legacySha256Hash)
        )
        assertFalse(
            "Legacy SHA-256 wrong password should fail",
            PasswordUtils.verifyPassword("wrongPass", legacySha256Hash)
        )
    }
}
