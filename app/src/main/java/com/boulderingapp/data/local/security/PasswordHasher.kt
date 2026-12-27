package com.boulderingapp.data.local.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordHashResult(
    val hashBase64: String,
    val saltBase64: String
)

/**
 * Pomocnik do bezpiecznego hashowania haseł zapisywanych lokalnie w SQLite
 * (PBKDF2-HMAC-SHA256 z losową solą i porównaniem stałoczasowym).
 */
object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16

    private val secureRandom = SecureRandom()

    fun hashPassword(password: String): PasswordHashResult {
        val salt = ByteArray(SALT_LENGTH_BYTES).also(secureRandom::nextBytes)
        val hash = deriveKey(password, salt)
        val encoder = Base64.getEncoder()
        return PasswordHashResult(
            hashBase64 = encoder.encodeToString(hash),
            saltBase64 = encoder.encodeToString(salt)
        )
    }

    fun verifyPassword(
        password: String,
        expectedHashBase64: String,
        saltBase64: String
    ): Boolean {
        val decoder = Base64.getDecoder()
        val salt = try {
            decoder.decode(saltBase64)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val expectedHash = try {
            decoder.decode(expectedHashBase64)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val actualHash = deriveKey(password, salt)
        return MessageDigest.isEqual(actualHash, expectedHash)
    }

    private fun deriveKey(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
