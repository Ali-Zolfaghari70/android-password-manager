
package at.fhjoanneum.passwordmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Manages password data and UI state.
 *
 * This ViewModel communicates with PasswordRepository
 * and provides saved password entries to the UI.
 *
 * Plaintext passwords must never be stored in this ViewModel.
 *
 * @property repository Repository used to manage password entries.
 */
class PasswordViewModel(
    private val repository: PasswordRepository
) : ViewModel() {

    /**
     * Observable list of all saved password entries.
     *
     * The UI automatically receives updates when the database changes.
     */
    val passwords: StateFlow<List<PasswordEntry>> =
        repository.getAllPasswords().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Stores an error message that can be displayed by the UI.
     */
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    /**
     * Adds a new encrypted password entry.
     *
     * The password must already be encrypted before calling this method.
     *
     * @param entry Encrypted password entry to save.
     */
    fun addPassword(entry: PasswordEntry) {
        viewModelScope.launch {
            try {
                repository.addPassword(entry)
                _errorMessage.value = null
            } catch (exception: Exception) {
                _errorMessage.value = "Could not save password entry."
            }
        }
    }

    /**
     * Updates an existing password entry.
     *
     * @param entry Updated password entry.
     */
    fun updatePassword(entry: PasswordEntry) {
        viewModelScope.launch {
            try {
                repository.updatePassword(entry)
                _errorMessage.value = null
            } catch (exception: Exception) {
                _errorMessage.value = "Could not update password entry."
            }
        }
    }

    /**
     * Deletes a password entry using its ID.
     *
     * @param id Unique ID of the entry to delete.
     */
    fun deletePassword(id: String) {
        viewModelScope.launch {
            try {
                repository.deletePassword(id)
                _errorMessage.value = null
            } catch (exception: Exception) {
                _errorMessage.value = "Could not delete password entry."
            }
        }
    }

    /**
     * Clears the current error message.
     */
    fun clearError() {
        _errorMessage.value = null
    }
}
