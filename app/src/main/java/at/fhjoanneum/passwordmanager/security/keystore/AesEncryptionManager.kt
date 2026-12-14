
package at.fhjoanneum.passwordmanager.security.keystore

import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

/**
 * Handles password encryption and decryption using AES-256-GCM.
 *
 * The encryption key is managed by KeystoreManager.
 * Biometric authentication is performed separately using BiometricPrompt.
 *
 * Initial key creation must only happen when the database contains
 * no previously encrypted password entries.
 *
 * @property keystoreManager Manages the AES key in Android Keystore.
 */
class AesEncryptionManager(
    private val keystoreManager: KeystoreManager
) {

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
    }

    /**
     * Creates a Cipher using the existing encryption key.
     *
     * This method never creates a replacement key.
     * The Cipher must be authenticated through BiometricPrompt
     * using a CryptoObject before calling doFinal().
     *
     * @return Initialized Cipher for encryption.
     * @throws IllegalStateException if the encryption key does not exist.
     */
    fun createEncryptionCipher(): Cipher {
        val secretKey = keystoreManager.getExistingSecretKey()
            ?: throw IllegalStateException(
                "The encryption key does not exist."
            )

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            secretKey
        )

        return cipher
    }

    /**
     * Creates a Cipher with a newly generated initial key.
     *
     * This method must only be called when no encrypted password
     * entries exist in the database.
     *
     * @return Initialized Cipher for initial encryption.
     */
    fun createInitialEncryptionCipher(): Cipher {
        val secretKey = keystoreManager.createNewSecretKey()

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.ENCRYPT_MODE,
            secretKey
        )

        return cipher
    }

    /**
     * Creates a Cipher prepared for password decryption.
     *
     * The existing key and original initialization vector
     * are required to decrypt the stored ciphertext.
     *
     * This method never creates a replacement key.
     *
     * @param initializationVector IV saved with the ciphertext.
     * @return Initialized Cipher for decryption.
     * @throws IllegalStateException if the encryption key does not exist.
     */
    fun createDecryptionCipher(
        initializationVector: ByteArray
    ): Cipher {
        val secretKey = keystoreManager.getExistingSecretKey()
            ?: throw IllegalStateException(
                "The encryption key does not exist."
            )

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey,
            GCMParameterSpec(
                GCM_TAG_LENGTH,
                initializationVector
            )
        )

        return cipher
    }


    /**
     * Replaces the existing encryption key with a new key.
     *
     * This method must only be called after all previously
     * encrypted password entries have been deleted.
     */
    fun resetEncryptionKey() {
        keystoreManager.createNewSecretKey()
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
