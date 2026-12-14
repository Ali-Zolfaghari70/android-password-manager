
package at.fhjoanneum.passwordmanager.data.repository

import at.fhjoanneum.passwordmanager.data.local.PasswordDao
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import kotlinx.coroutines.flow.Flow

/**
 * Implements the PasswordRepository interface.
 *
 * This class connects the application's repository layer
 * with the Room database through PasswordDao.
 *
 * It provides operations to add, retrieve, update,
 * and delete password entries.
 *
 * @property passwordDao DAO used to access the password database.
 */
class PasswordRepositoryImpl(
    private val passwordDao: PasswordDao
) : PasswordRepository {

    /**
     * Returns all saved password entries.
     *
     * Flow automatically emits updated data when the database changes.
     *
     * @return Flow containing a list of password entries.
     */
    override fun getAllPasswords(): Flow<List<PasswordEntry>> {
        return passwordDao.getAllPasswords()
    }

    /**
     * Finds a password entry using its unique ID.
     *
     * @param id Unique ID of the password entry.
     * @return The matching entry, or null if it does not exist.
     */
    override suspend fun getPasswordById(id: String): PasswordEntry? {
        return passwordDao.getPasswordById(id)
    }

    /**
     * Saves a new password entry in the database.
     *
     * The password must already be encrypted before this method is called.
     *
     * @param entry Password entry to save.
     */
    override suspend fun addPassword(entry: PasswordEntry) {
        passwordDao.insertPassword(entry)
    }

    /**
     * Updates an existing password entry.
     *
     * @param entry Updated password entry.
     */
    override suspend fun updatePassword(entry: PasswordEntry) {
        passwordDao.updatePassword(entry)
    }

    /**
     * Deletes a password entry using its unique ID.
     *
     * @param id Unique ID of the entry to delete.
     */
    override suspend fun deletePassword(id: String) {
        passwordDao.deletePassword(id)
    }

    /**
     * Deletes all saved password entries.
     *
     * This operation is used when the encryption key becomes invalid.
     */
    override suspend fun deleteAllPasswords() {
        passwordDao.deleteAllPasswords()
    }
}
