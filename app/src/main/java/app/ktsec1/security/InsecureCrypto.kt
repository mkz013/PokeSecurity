package app.ktsec1.security

import android.util.Base64

/**
 * Intentionally unsafe XOR-based "encryption" used only to satisfy the assignment requirement.
 * This should never be used in production applications.
 */
object InsecureCrypto {
    private const val XOR_KEY = "KtSecUnsafeKey"

    fun encryptPassword(plain: String): String {
        val plainBytes = plain.toByteArray(Charsets.UTF_8)
        val keyBytes = XOR_KEY.toByteArray(Charsets.UTF_8)
        val encrypted = ByteArray(plainBytes.size) { index ->
            (plainBytes[index].toInt() xor keyBytes[index % keyBytes.size].toInt()).toByte()
        }
        return Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

    fun decryptPassword(encrypted: String): String {
        val cipherBytes = Base64.decode(encrypted, Base64.NO_WRAP)
        val keyBytes = XOR_KEY.toByteArray(Charsets.UTF_8)
        val decrypted = ByteArray(cipherBytes.size) { index ->
            (cipherBytes[index].toInt() xor keyBytes[index % keyBytes.size].toInt()).toByte()
        }
        return decrypted.toString(Charsets.UTF_8)
    }
}

