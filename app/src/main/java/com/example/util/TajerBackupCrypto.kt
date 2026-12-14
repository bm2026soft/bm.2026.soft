package com.example.util

import org.json.JSONObject
import java.io.File
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Authenticated AES-256-GCM encryption/decryption for password-protected Tajer Pro backups.
 * Uses PBKDF2WithHmacSHA256 (120,000 iterations) and always wipes the password CharArray in finally {}.
 */
object TajerBackupCrypto {

    const val ENVELOPE_FORMAT = "TAJER_ENCRYPTED_BACKUP_V1"
    private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val KDF_ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128

    fun isEncryptedBackupFile(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() == 0L) return false
        return runCatching {
            val headBytes = file.inputStream().use { input ->
                val buf = ByteArray(512)
                val n = input.read(buf)
                if (n <= 0) "" else String(buf, 0, n, Charsets.UTF_8)
            }
            headBytes.contains(ENVELOPE_FORMAT)
        }.getOrDefault(false)
    }

    fun isEncryptedBackupBytes(raw: ByteArray): Boolean {
        if (raw.isEmpty()) return false
        val prefix = String(raw, 0, minOf(raw.size, 512), Charsets.UTF_8)
        return prefix.contains(ENVELOPE_FORMAT)
    }

    fun encryptFile(inputFile: File, outputFile: File, password: CharArray) {
        try {
            require(inputFile.exists() && inputFile.isFile) { "ملف النسخة الاحتياطية غير موجود" }
            require(password.isNotEmpty()) { "كلمة المرور مطلوبة للتشفير" }

            val plainBytes = inputFile.readBytes()
            val rng = SecureRandom()
            val salt = ByteArray(SALT_BYTES).also { rng.nextBytes(it) }
            val iv = ByteArray(IV_BYTES).also { rng.nextBytes(it) }

            val keyBytes = deriveAesKey(password, salt, KDF_ITERATIONS)
            try {
                val secretKey = SecretKeySpec(keyBytes, "AES")
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
                val cipherBytes = cipher.doFinal(plainBytes)

                val encoder = Base64.getEncoder()
                val envelope = JSONObject().apply {
                    put("format", ENVELOPE_FORMAT)
                    put("kdf", KDF_ALGORITHM)
                    put("iterations", KDF_ITERATIONS)
                    put("saltB64", encoder.encodeToString(salt))
                    put("ivB64", encoder.encodeToString(iv))
                    put("ciphertextB64", encoder.encodeToString(cipherBytes))
                }
                outputFile.parentFile?.mkdirs()
                outputFile.writeText(envelope.toString(), Charsets.UTF_8)
            } finally {
                keyBytes.fill(0)
            }
        } finally {
            password.fill('\u0000')
        }
    }

    fun decryptFile(inputFile: File, outputFile: File, password: CharArray) {
        try {
            require(inputFile.exists() && inputFile.isFile) { "الملف المشفر غير موجود" }
            require(password.isNotEmpty()) { "يرجى إدخال كلمة المرور" }

            val rawJson = inputFile.readText(Charsets.UTF_8)
            val envelope = runCatching { JSONObject(rawJson) }.getOrElse {
                throw SecurityException("صيغة الملف المشفر غير صالحة")
            }

            val format = envelope.optString("format", "")
            if (format != ENVELOPE_FORMAT) {
                throw SecurityException("نسخة التشفير غير مدعومة")
            }

            val iterations = envelope.optInt("iterations", KDF_ITERATIONS).coerceIn(10_000, 1_000_000)
            val decoder = Base64.getDecoder()
            val salt = runCatching { decoder.decode(envelope.getString("saltB64")) }
                .getOrElse { throw SecurityException("بيانات التشفير غير صالحة") }
            val iv = runCatching { decoder.decode(envelope.getString("ivB64")) }
                .getOrElse { throw SecurityException("بيانات التشفير غير صالحة") }
            val cipherBytes = runCatching { decoder.decode(envelope.getString("ciphertextB64")) }
                .getOrElse { throw SecurityException("بيانات التشفير غير صالحة") }

            val keyBytes = deriveAesKey(password, salt, iterations)
            try {
                val secretKey = SecretKeySpec(keyBytes, "AES")
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
                val plainBytes = try {
                    cipher.doFinal(cipherBytes)
                } catch (_: AEADBadTagException) {
                    throw SecurityException("كلمة المرور غير صحيحة أو الملف مشفر تالف")
                }

                outputFile.parentFile?.mkdirs()
                outputFile.writeBytes(plainBytes)
            } finally {
                keyBytes.fill(0)
            }
        } finally {
            password.fill('\u0000')
        }
    }

    private fun deriveAesKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
