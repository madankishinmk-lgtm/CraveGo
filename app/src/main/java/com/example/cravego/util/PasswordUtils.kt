package com.example.cravego.util

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordUtils {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256 // in bits
    private const val SALT_SIZE = 16   // 16 bytes = 128 bits

    /**
     * Hashes a password using PBKDF2 with HMAC-SHA256 and a cryptographically secure random salt.
     * Returns string formatted as: pbkdf2:<iterations>:<hexSalt>:<hexHash>
     */
    fun hashPassword(password: String): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_SIZE)
        random.nextBytes(salt)

        val hash = pbkdf2(password, salt, ITERATIONS, KEY_LENGTH)

        val hexSalt = salt.toHexString()
        val hexHash = hash.toHexString()

        return "pbkdf2:$ITERATIONS:$hexSalt:$hexHash"
    }

    /**
     * Verifies a password against a stored hash string.
     * Supports both PBKDF2 salted hashes and legacy plain SHA-256 hashes for backward compatibility.
     */
    fun verifyPassword(password: String, storedHash: String): Boolean {
        return if (storedHash.startsWith("pbkdf2:")) {
            val parts = storedHash.split(":")
            if (parts.size != 4) return false
            val iterations = parts[1].toIntOrNull() ?: return false
            val salt = parts[2].hexToByteArrayOrNull() ?: return false
            val expectedHash = parts[3].hexToByteArrayOrNull() ?: return false

            val computedHash = pbkdf2(password, salt, iterations, expectedHash.size * 8)
            constantTimeEquals(computedHash, expectedHash)
        } else {
            // Backward compatibility for legacy plain SHA-256 hashes
            hashLegacySha256(password) == storedHash
        }
    }

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int, keyLengthBits: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, keyLengthBits)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }

    private fun hashLegacySha256(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var result = 0
        for (i in a.indices) {
            result = result or (a[i].toInt() xor b[i].toInt())
        }
        return result == 0
    }

    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02x".format(it) }
    }

    private fun String.hexToByteArrayOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        return try {
            ByteArray(length / 2) { i ->
                substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        } catch (e: NumberFormatException) {
            null
        }
    }
}
