package com.pocketos.app.core.backup

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BackupCrypto {

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    private const val AES_GCM = "AES/GCM/NoPadding"

    private val secureRandom = SecureRandom()

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    data class EncryptedBlob(
        val cipherBase64: String,
        val saltBase64: String,
        val ivBase64: String
    )

    fun encrypt(plaintext: String, password: String): EncryptedBlob {
        require(password.isNotEmpty()) { "Password must not be empty for encrypted backup." }
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val secretKey = deriveKey(password, salt)

        val cipher = Cipher.getInstance(AES_GCM)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))

        val encoder = Base64.getEncoder()
        return EncryptedBlob(
            cipherBase64 = encoder.encodeToString(cipherBytes),
            saltBase64 = encoder.encodeToString(salt),
            ivBase64 = encoder.encodeToString(iv)
        )
    }

    fun decrypt(
        cipherBase64: String,
        saltBase64: String,
        ivBase64: String,
        password: String
    ): Result<String> {
        return try {
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(saltBase64)
            val iv = decoder.decode(ivBase64)
            val cipherBytes = decoder.decode(cipherBase64)
            val secretKey = deriveKey(password, salt)

            val cipher = Cipher.getInstance(AES_GCM)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            val plainBytes = cipher.doFinal(cipherBytes)
            Result.success(String(plainBytes, StandardCharsets.UTF_8))
        } catch (_: AEADBadTagException) {
            Result.failure(IllegalArgumentException("Incorrect backup password or corrupted encrypted data."))
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Failed to decrypt backup: ${e.localizedMessage ?: "Invalid format"}"))
        }
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }
}
