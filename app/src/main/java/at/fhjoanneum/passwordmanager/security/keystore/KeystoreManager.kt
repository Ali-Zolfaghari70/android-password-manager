
package at.fhjoanneum.passwordmanager.security.keystore

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Manages the AES encryption key using Android Keystore.
 *
 * The key is generated and stored securely by Android.
 * Biometric authentication is required for every cryptographic operation.
 */
class KeystoreManager {

    companion object {
        private const val KEY_ALIAS = "password_manager_aes_key"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    }

    /**
     * Returns the existing AES key or creates a new one.
     *
     * @return The AES secret key stored in Android Keystore.
     */
    fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }

        val existingKey = keyStore.getKey(KEY_ALIAS, null)

        if (existingKey is SecretKey) {
            return existingKey
        }

        return generateSecretKey()
    }

    /**
     * Generates a new AES-256 key in Android Keystore.
     *
     * The key requires strong biometric authentication
     * for every encryption or decryption operation.
     *
     * The key is invalidated when a new biometric credential
     * is enrolled on the device.
     *
     * @return The newly generated AES secret key.
     */
    private fun generateSecretKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationParameters(
                0,
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
            .setInvalidatedByBiometricEnrollment(true)
            .build()

        keyGenerator.init(keySpec)

        return keyGenerator.generateKey()
    }
}
