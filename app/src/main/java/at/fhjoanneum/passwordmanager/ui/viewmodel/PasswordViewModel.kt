
package at.fhjoanneum.passwordmanager.ui.viewmodel

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import at.fhjoanneum.passwordmanager.security.PasswordManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Manages password data and UI state.
 *
 * Password encryption and biometric authentication
 * are handled by PasswordManager.
 *
 * Plaintext passwords are never stored in the database
 * or in a persistent ViewModel state.
 *
 * @property repository Repository used to access password entries.
 * @property passwordManager Handles encryption and biometric authentication.
 */
class PasswordViewModel(
    private val repository: PasswordRepository,
    private val passwordManager: PasswordManager
) : ViewModel() {

    /**
     * Observable list of all saved password entries.
     *
     * The UI receives updates whenever the database changes.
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
     * Stores the decrypted password temporarily for display.
     */
    private val _decryptedPassword = MutableStateFlow<String?>(null)
    val decryptedPassword: StateFlow<String?> = _decryptedPassword

    /**
     * Saves a password after biometric authentication and encryption.
     *
     * @param activity Activity used to display the biometric prompt.
     * @param title Title of the password entry.
     * @param username Username associated with the entry.
     * @param password Plaintext password to encrypt.
     * @param onSuccess Callback invoked after successful storage.
     */
    fun savePassword(
        activity: FragmentActivity,
        title: String,
        username: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        passwordManager.savePassword(
            activity = activity,
            scope = viewModelScope,
            title = title,
            username = username,
            password = password
        ) { result ->
            result.onSuccess {
                _errorMessage.value = null
                onSuccess()
            }.onFailure { exception ->
                _errorMessage.value =
                    exception.message ?: "Could not save password entry."
            }
        }
    }

    /**
     * Requests biometric authentication before revealing a password.
     *
     * @param activity Activity used to display the biometric prompt.
     * @param entry Password entry to decrypt.
     */
    fun revealPassword(
        activity: FragmentActivity,
        entry: PasswordEntry
    ) {
        _decryptedPassword.value = null

        passwordManager.revealPassword(
            activity = activity,
            scope = viewModelScope,
            entry = entry
        ) { result ->
            result.onSuccess { password ->
                _decryptedPassword.value = password
                _errorMessage.value = null
            }.onFailure { exception ->
                _errorMessage.value =
                    exception.message ?: "Could not decrypt password."
            }
        }
    }

    /**
     * Hides and clears the temporarily displayed password.
     */
    fun hidePassword() {
        _decryptedPassword.value = null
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
                _decryptedPassword.value = null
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
