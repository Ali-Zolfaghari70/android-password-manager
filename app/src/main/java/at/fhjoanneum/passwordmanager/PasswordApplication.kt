
package at.fhjoanneum.passwordmanager

import android.app.Application
import at.fhjoanneum.passwordmanager.data.local.DatabaseProvider
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepositoryImpl
import at.fhjoanneum.passwordmanager.security.PasswordManager
import at.fhjoanneum.passwordmanager.security.biometric.BiometricPromptManager
import at.fhjoanneum.passwordmanager.security.keystore.AesEncryptionManager
import at.fhjoanneum.passwordmanager.security.keystore.KeystoreManager

/**
 * Main Application class.
 *
 * Initializes the database, repository and security components
 * used by the application.
 */
class PasswordApplication : Application() {

    /**
     * Provides the Room database instance.
     *
     * The database is created only when it is first accessed.
     */
    val database by lazy {
        DatabaseProvider.getDatabase(this)
    }

    /**
     * Provides the password repository.
     *
     * The repository uses the DAO from the Room database.
     */
    val passwordRepository: PasswordRepository by lazy {
        PasswordRepositoryImpl(database.passwordDao())
    }

    /**
     * Provides the Android Keystore manager.
     *
     * This component manages the AES encryption key.
     */
    private val keystoreManager by lazy {
        KeystoreManager()
    }

    /**
     * Provides the AES encryption manager.
     */
    private val encryptionManager by lazy {
        AesEncryptionManager(keystoreManager)
    }

    /**
     * Provides the biometric authentication manager.
     */
    private val biometricPromptManager by lazy {
        BiometricPromptManager()
    }

    /**
     * Provides the central password management component.
     *
     * It coordinates encryption, biometric authentication
     * and database operations.
     */
    val passwordManager: PasswordManager by lazy {
        PasswordManager(
            repository = passwordRepository,
            encryptionManager = encryptionManager,
            biometricPromptManager = biometricPromptManager
        )
    }
}
