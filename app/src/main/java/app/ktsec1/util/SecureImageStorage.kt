package app.ktsec1.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.ByteArrayOutputStream
import java.io.File

object SecureImageStorage {

    private const val PROFILE_IMAGE_DIR = "secure_profile_images"
    private const val IMAGE_QUALITY = 85

    /**
     * Saves an encrypted profile image to internal storage
     * @param context Application context
     * @param bitmap The bitmap to encrypt and save
     * @return The file path to the encrypted image, or null if failed
     */
    fun saveEncryptedImage(context: Context, bitmap: Bitmap): String? {
        return try {
            // Create directory for encrypted images if it doesn't exist
            val imageDir = File(context.filesDir, PROFILE_IMAGE_DIR)
            if (!imageDir.exists()) {
                imageDir.mkdirs()
            }

            // Generate unique filename
            val fileName = "profile_${System.currentTimeMillis()}.enc"
            val file = File(imageDir, fileName)

            // Create MasterKey for encryption
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            // Create EncryptedFile
            val encryptedFile = EncryptedFile.Builder(
                context,
                file,
                masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()

            // Convert bitmap to byte array
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, IMAGE_QUALITY, byteArrayOutputStream)
            val imageBytes = byteArrayOutputStream.toByteArray()

            // Write encrypted data
            encryptedFile.openFileOutput().use { outputStream ->
                outputStream.write(imageBytes)
            }

            // Return the absolute path
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Loads and decrypts a profile image from internal storage
     * @param context Application context
     * @param filePath The absolute path to the encrypted image
     * @return The decrypted bitmap, or null if failed
     */
    fun loadEncryptedImage(context: Context, filePath: String?): Bitmap? {
        if (filePath.isNullOrEmpty()) return null

        return try {
            val file = File(filePath)
            if (!file.exists()) return null

            // Create MasterKey for decryption
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            // Create EncryptedFile
            val encryptedFile = EncryptedFile.Builder(
                context,
                file,
                masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()

            // Read and decrypt data
            val decryptedBytes = encryptedFile.openFileInput().use { inputStream ->
                inputStream.readBytes()
            }

            // Convert bytes to bitmap
            BitmapFactory.decodeByteArray(decryptedBytes, 0, decryptedBytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Deletes an encrypted profile image
     * @param filePath The absolute path to the encrypted image
     */
    fun deleteEncryptedImage(filePath: String?) {
        if (filePath.isNullOrEmpty()) return

        try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Cleans up old profile images, keeping only the most recent one
     * @param context Application context
     * @param currentImagePath The path of the current image to keep
     */
    fun cleanupOldImages(context: Context, currentImagePath: String?) {
        try {
            val imageDir = File(context.filesDir, PROFILE_IMAGE_DIR)
            if (!imageDir.exists()) return

            imageDir.listFiles()?.forEach { file ->
                if (file.absolutePath != currentImagePath) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

