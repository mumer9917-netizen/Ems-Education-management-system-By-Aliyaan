package com.ignitescience.academy.data.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashSecret(secret: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(secret.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.encodeToString(derived, Base64.NO_WRAP)
    }

    private val RECOVERY_ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray()

    fun verifySecret(secret: String, saltBase64: String, expectedHashBase64: String): Boolean {
        if (saltBase64.isBlank() || expectedHashBase64.isBlank()) return false
        val actual = Base64.decode(hashSecret(secret, saltBase64), Base64.NO_WRAP)
        val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
        return MessageDigest.isEqual(actual, expected)
    }

    fun generateRecoveryCode(): String {
        val random = SecureRandom()
        val chars = CharArray(12) { RECOVERY_ALPHABET[random.nextInt(RECOVERY_ALPHABET.size)] }
        val raw = String(chars)
        return "EMS-${raw.substring(0, 4)}-${raw.substring(4, 8)}-${raw.substring(8, 12)}"
    }

    fun normalizeRecoveryAnswer(answer: String): String {
        return answer.trim().replace(Regex("\\s+"), " ").lowercase()
    }

    fun normalizeRecoveryCode(code: String): String {
        val cleaned = code.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        return if (cleaned.length == 12) "EMS$cleaned" else cleaned
    }
}
