package com.ervanurtemel.securenotvault

import android.util.Base64
import java.io.ByteArrayOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

object CryptoHelper {
    // The most modern mode of AES encryption.
    // It not only encrypts the data but also checks whether
    // the data has been modified by an attacker during transmission.
    // This is called Authenticated Encryption.
    private const val AES_MODE = "AES/GCM/NoPadding"
    fun encrypt(text: String): String {
        // The digital key used by AES to lock and unlock data.
        // The key is generated and stored securely by KeyStoreHelper.
        val secretKey = KeyStoreHelper.getOrCreateSecretKey()
        // Cipher handles encryption and decryption operations.
        val cipher = Cipher.getInstance(AES_MODE)
        // Sets the cipher to encryption mode.
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        // IV (Initialization Vector) is a starting value.
        // cipher.iv gives us the randomly generated IV.
        // Thanks to IV, encrypting the same note multiple times
        // produces different encrypted outputs each time.
        val iv = cipher.iv
        // Converts plain text into encrypted data.
        val encryptedBytes = cipher.doFinal(text.toByteArray(Charsets.UTF_8))
        /*
        Creates a temporary, empty, flexible memory container.
        The purpose is to combine different byte arrays
        into one complete byte array.
        */
        val outputStream = ByteArrayOutputStream()
        outputStream.write(iv)
        outputStream.write(encryptedBytes)
        return Base64.encodeToString(
            outputStream.toByteArray(),
            Base64.NO_WRAP
        )
    }

    // Decrypts encrypted data.
    fun decrypt(encryptedText: String): String {
        return try {
            val secretKey = KeyStoreHelper.getOrCreateSecretKey()
            val decodedBytes =
                Base64.decode(encryptedText, Base64.NO_WRAP)
            val iv = decodedBytes.copyOfRange(0, 12)
            val encryptedBytes =
                decodedBytes.copyOfRange(12, decodedBytes.size)
            val cipher = Cipher.getInstance(AES_MODE)
            // Connects IV with the cipher using a 128-bit authentication length.
            val spec = GCMParameterSpec(128, iv)
            cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey,
                spec
            )
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(
                decryptedBytes,
                Charsets.UTF_8
            )
        } catch (e: Exception) {
            "Decryption Error"
        }
    }
}