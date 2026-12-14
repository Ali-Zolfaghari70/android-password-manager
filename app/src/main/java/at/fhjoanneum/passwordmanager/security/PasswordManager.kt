
package at.fhjoanneum.passwordmanager.security

import android.security.keystore.KeyPermanentlyInvalidatedException
import androidx.fragment.app.FragmentActivity
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import at.fhjoanneum.passwordmanager.security.biometric.BiometricPromptManager
import at.fhjoanneum.passwordmanager.security.keystore.AesEncryptionManager
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Coordinates biometric authentication, password encryption,
 * decryption, and secure password storage.
 *
 * Passwords are encrypted before they are saved to the database.
 * Decryption is performed only after successful biometric authentication.
 *
 * @property repository Stores encrypted password entries.
 * @property encryptionManager Handles AES-256-GCM encryption and decryption.
 * @property biometricPromptManager Handles biometric authentication.
 */
class PasswordManager(
    private val repository: PasswordRepository,
    private val encryptionManager: AesEncryptionManager,
    private val biometricPromptManager: BiometricPromptManager
) {

    /**
     * Prepares an encryption Cipher without replacing an existing key.
     *
     * A new initial key is created only if the database contains
     * no password entries.
     *
     * @return Initialized encryption Cipher.
     */
    private suspend fun prepareEncryptionCipher() =
        withContext(Dispatchers.IO) {
            val existingEntries = repository.getAllPasswords().first()

            if (existingEntries.isEmpty()) {
                encryptionManager.createInitialEncryptionCipher()
            } else {
                encryptionManager.createEncryptionCipher()
            }
        }

    /**
     * Converts a permanently invalidated key exception
     * into an application-specific exception.
     *
     * @param exception Original Keystore exception.
     * @return Application-specific exception.
     */
    private fun createInvalidatedKeyException(
        exception: KeyPermanentlyInvalidatedException
    ): InvalidatedEncryptionKeyException {
        return InvalidatedEncryptionKeyException(exception)
    }

    /**
     * Encrypts and saves a password after successful biometric authentication.
     *
     * @param activity Activity used to display the biometric prompt.
     * @param scope Coroutine scope used for asynchronous operations.
     * @param title Entry title.
     * @param username Username associated with the entry.
     * @param password Plaintext password entered by the user.
     * @param onResult Returns the result of the save operation.
     */
    fun savePassword(
        activity: FragmentActivity,
        scope: CoroutineScope,
        title: String,
        username: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        scope.launch {
            try {
                val cipher = prepareEncryptionCipher()

                biometricPromptManager.authenticate(
                    activity = activity,
                    cipher = cipher,
                    onSuccess = { authenticatedCipher ->
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    val encryptedPassword =
                                        encryptionManager.encrypt(
                                            authenticatedCipher,
                                            password
                                        )

                                    val initializationVector =
                                        encryptionManager.getInitializationVector(
                                            authenticatedCipher
                                        )

                                    val currentTime = System.currentTimeMillis()

                                    val entry = PasswordEntry(
                                        id = UUID.randomUUID().toString(),
                                        title = title,
                                        username = username,
                                        encryptedPassword = encryptedPassword,
                                        initializationVector = initializationVector,
                                        createdAt = currentTime,
                                        updatedAt = currentTime
                                    )

                                    repository.addPassword(entry)
                                }

                                onResult(Result.success(Unit))

                            } catch (exception: KeyPermanentlyInvalidatedException) {
                                onResult(
                                    Result.failure(
                                        createInvalidatedKeyException(exception)
                                    )
                                )
                            } catch (exception: Exception) {
                                onResult(Result.failure(exception))
                            }
                        }
                    },
                    onError = { errorMessage ->
                        onResult(Result.failure(Exception(errorMessage)))
                    },
                    onFailed = {
                        // Authentication failed.
                        // The user can try again.
                    }
                )

            } catch (exception: KeyPermanentlyInvalidatedException) {
                onResult(
                    Result.failure(
                        createInvalidatedKeyException(exception)
                    )
                )
            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }

    /**
     * Decrypts a saved password after successful biometric authentication.
     *
     * @param activity Activity used to display the biometric prompt.
     * @param scope Coroutine scope used for asynchronous operations.
     * @param entry Password entry containing encrypted data and its IV.
     * @param onResult Returns the decrypted password or an error.
     */
    fun revealPassword(
        activity: FragmentActivity,
        scope: CoroutineScope,
        entry: PasswordEntry,
        onResult: (Result<String>) -> Unit
    ) {
        scope.launch {
            try {
                val cipher = withContext(Dispatchers.IO) {
                    encryptionManager.createDecryptionCipher(
                        entry.initializationVector
                    )
                }

                biometricPromptManager.authenticate(
                    activity = activity,
                    cipher = cipher,
                    onSuccess = { authenticatedCipher ->
                        scope.launch {
                            try {
                                val decryptedPassword = withContext(Dispatchers.IO) {
                                    encryptionManager.decrypt(
                                        authenticatedCipher,
                                        entry.encryptedPassword
                                    )
                                }

                                onResult(Result.success(decryptedPassword))

                            } catch (exception: KeyPermanentlyInvalidatedException) {
                                onResult(
                                    Result.failure(
                                        createInvalidatedKeyException(exception)
                                    )
                                )
                            } catch (exception: Exception) {
                                onResult(Result.failure(exception))
                            }
                        }
                    },
                    onError = { errorMessage ->
                        onResult(Result.failure(Exception(errorMessage)))
                    },
                    onFailed = {
                        // Authentication failed.
                        // The password remains hidden.
                    }
                )

            } catch (exception: KeyPermanentlyInvalidatedException) {
                onResult(
                    Result.failure(
                        createInvalidatedKeyException(exception)
                    )
                )
            } catch (exception: Exception) {
                onResult(Result.failure(exception))
            }
        }
    }

    /**
     * Resets the encryption key after explicit user confirmation.
     *
     * All previously encrypted password entries are deleted first.
     * A new encryption key is created only after the deletion succeeds.
     *
     * This operation is irreversible.
     */
    suspend fun resetEncryptionKey() {
        withContext(Dispatchers.IO) {
            repository.deleteAllPasswords()
            encryptionManager.resetEncryptionKey()
        }
    }
}
