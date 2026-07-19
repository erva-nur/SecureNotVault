package com.ervanurtemel.securenotvault

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey


// Singleton structure that can be accessed with one name from everywhere.
object KeyStoreHelper {


    // Defines that the encryption key will be stored inside
    // the hardware-backed Android KeyStore.
    private const val PROVIDER = "AndroidKeyStore"


    // The name used to access our encryption key.
    // Think of this as the name of the secure key storage box.
    private const val KEY_ALIAS = "SecureNoteVaultKey"


    // SecretKey is the key used by AES algorithms
    // to encrypt and decrypt data.
    fun getOrCreateSecretKey(): SecretKey {


        // Opens the Android KeyStore security area.
        val keyStore = KeyStore.getInstance(PROVIDER)

        keyStore.load(null)


        // If the key was generated before,
        // retrieve it directly from KeyStore.
        if (keyStore.containsAlias(KEY_ALIAS)) {

            val entry =
                keyStore.getEntry(KEY_ALIAS, null)
                        as KeyStore.SecretKeyEntry

            return entry.secretKey
        }


        // If the key is being created for the first time,
        // generate it using KeyGenerator.
        val keyGenerator =
            KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                PROVIDER
            )


        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )

            .setBlockModes(
                KeyProperties.BLOCK_MODE_GCM
            )

            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )

            // Key length. AES-256 is a high-level security standard.
            .setKeySize(256)

            .build()


        keyGenerator.init(spec)


        return keyGenerator.generateKey()
    }
}