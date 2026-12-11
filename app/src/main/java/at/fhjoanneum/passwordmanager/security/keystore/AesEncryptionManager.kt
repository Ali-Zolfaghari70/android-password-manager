
package at.fhjoanneum.passwordmanager.security.keystore

import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

/**
 * Handles password encryption and decryption using AES-256-GCM.
 *
 * The encryption key is managed by KeystoreManager.
 * Biometric authentication is performed separately using BiometricPrompt.
 */
class AesEncryptionManager(
    private val keystoreManager: KeystoreManager
) {

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
    }

    /**
     * Creates a Cipher prepared for password encryption.
     *
     * The returned Cipher must be passed to BiometricPrompt
     * using a CryptoObject before calling doFinal().
     *
     * @return Initialized Cipher for encryption.
     */
    fun createEncryptionCipher(): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            keystoreManager.getOrCreateSecretKey()
        )

        return cipher
    }

    /**
     * Creates a Cipher prepared for password decryption.
     *
     * The original initialization vector is required
     * to decrypt the stored ciphertext.
     *
     * The returned Cipher must be authenticated using
     * BiometricPrompt before calling doFinal().
     *
     * @param initializationVector IV saved with the ciphertext.
     * @return Initialized Cipher for decryption.
     */
    fun createDecryptionCipher(
        initializationVector: ByteArray
    ): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE,
            keystoreManager.getOrCreateSecretKey(),
            GCMParameterSpec(
                GCM_TAG_LENGTH,
                initializationVector
            )
        )

        return cipher
    }

    /**
     * Encrypts a password using an authenticated Cipher.
     *
     * This method must only be called after successful
     * biometric authentication.
     *
     * @param cipher Authenticated encryption Cipher.
     * @param password Plaintext password to encrypt.
     * @return Encrypted password as a byte array.
     */
    fun encrypt(
        cipher: Cipher,
        password: String
    ): ByteArray {
        return cipher.doFinal(
            password.toByteArray(StandardCharsets.UTF_8)
        )
    }

    /**
     * Decrypts a password using an authenticated Cipher.
     *
     * This method must only be called after successful
     * biometric authentication.
     *
     * @param cipher Authenticated decryption Cipher.
     * @param encryptedPassword Encrypted password data.
     * @return Original password as a String.
     */
    fun decrypt(
        cipher: Cipher,
        encryptedPassword: ByteArray
    ): String {
        val decryptedBytes = cipher.doFinal(encryptedPassword)

        return String(
            decryptedBytes,
            StandardCharsets.UTF_8
        )
    }

    /**
     * Returns the initialization vector generated during encryption.
     *
     * The IV must be stored together with the ciphertext.
     *
     * @param cipher Encryption Cipher.
     * @return Initialization vector.
     */
    fun getInitializationVector(cipher: Cipher): ByteArray {
        return cipher.iv
    }
}
