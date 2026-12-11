
package at.fhjoanneum.passwordmanager

import android.app.Application
import at.fhjoanneum.passwordmanager.data.local.DatabaseProvider
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepositoryImpl

/**
 * Main Application class.
 *
 * Initializes the database and repository used by the application.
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
}
