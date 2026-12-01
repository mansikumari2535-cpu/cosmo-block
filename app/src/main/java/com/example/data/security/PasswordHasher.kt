package com.example.data.security

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private const val ITERATIONS = 120_000
    private const val ALG_SHA256 = "PBKDF2WithHmacSHA256"
    private const val ALG_SHA1 = "PBKDF2WithHmacSHA1"

    private val random = SecureRandom()

    fun hashPassword(password: CharArray): String {
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        val (algTag, derived) = deriveKey(password, salt, ITERATIONS, preferSha256 = true)
        return "$algTag$$ITERATIONS$${salt.toHex()}$${derived.toHex()}"
    }

    fun verifyPassword(password: CharArray, storedHash: String): Boolean {
        val parts = storedHash.split('$')
        if (parts.size != 4) return false
        val algTag = parts[0]
        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = parts[2].fromHexOrNull() ?: return false
        val expected = parts[3].fromHexOrNull() ?: return false

        val preferSha256 = algTag == "pbkdf2_sha256"
        val (_, actual) = deriveKey(password, salt, iterations, preferSha256 = preferSha256)
        return MessageDigest.isEqual(expected, actual)
    }

    fun generateSessionToken(): String {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return bytes.toHex()
    }

    fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(value.toByteArray(Charsets.UTF_8)).toHex()
    }

    private fun deriveKey(
        password: CharArray,
        salt: ByteArray,
        iterations: Int,
        preferSha256: Boolean
    ): Pair<String, ByteArray> {
        val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
        return try {
            val alg = if (preferSha256) ALG_SHA256 else ALG_SHA1
            val factory = SecretKeyFactory.getInstance(alg)
            val tag = if (preferSha256) "pbkdf2_sha256" else "pbkdf2_sha1"
            tag to factory.generateSecret(spec).encoded
        } catch (_: NoSuchAlgorithmException) {
            val factory = SecretKeyFactory.getInstance(ALG_SHA1)
            "pbkdf2_sha1" to factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHexOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        return try {
            ByteArray(length / 2) { i ->
                substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        } catch (_: NumberFormatException) {
            null
        }
    }
}
