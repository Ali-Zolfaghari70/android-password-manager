
package at.fhjoanneum.passwordmanager.data.repository

import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import kotlinx.coroutines.flow.Flow

interface PasswordRepository {

    // Observe all saved password entries
    fun getAllPasswords(): Flow<List<PasswordEntry>>

    // Get one password entry by its ID
    suspend fun getPasswordById(id: String): PasswordEntry?

    // Add a new password entry
    suspend fun addPassword(entry: PasswordEntry)

    // Update an existing password entry
    suspend fun updatePassword(entry: PasswordEntry)

    // Delete a password entry
    suspend fun deletePassword(id: String)

    /**
     * Deletes all saved password entries.
     *
     * This operation is used when the encryption key becomes invalid.
     */
    suspend fun deleteAllPasswords()
}
