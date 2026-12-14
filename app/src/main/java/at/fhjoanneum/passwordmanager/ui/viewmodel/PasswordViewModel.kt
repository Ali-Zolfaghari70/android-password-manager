
package at.fhjoanneum.passwordmanager.ui.viewmodel

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import at.fhjoanneum.passwordmanager.security.InvalidatedEncryptionKeyException
import at.fhjoanneum.passwordmanager.security.PasswordManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for managing password entries.
 *
 * Coordinates UI actions with the repository and PasswordManager.
 * Exposes observable states to the Compose UI.
 *
 * @property repository Provides access to stored password entries.
 * @property passwordManager Handles encryption and biometric authentication.
 */
class PasswordViewModel(
    private val repository: PasswordRepository,
    private val passwordManager: PasswordManager
) : ViewModel() {

    /**
     * Observable list of saved password entries.
     */
    val passwords: StateFlow<List<PasswordEntry>> =
        repository.getAllPasswords().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _decryptedPassword = MutableStateFlow<String?>(null)
    val decryptedPassword: StateFlow<String?> =
        _decryptedPassword.asStateFlow()

    /**
     * Indicates whether the encryption key requires a reset.
     */
    private val _keyResetRequired = MutableStateFlow(false)
    val keyResetRequired: StateFlow<Boolean> =
        _keyResetRequired.asStateFlow()

    /**
     * Indicates whether the key reset operation is running.
     */
    private val _isResettingKey = MutableStateFlow(false)
    val isResettingKey: StateFlow<Boolean> =
        _isResettingKey.asStateFlow()

    /**
     * Saves a password after biometric authentication.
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
                _keyResetRequired.value = false
                onSuccess()
            }.onFailure { exception ->
                handlePasswordError(exception)
            }
        }
    }

    /**
     * Reveals a password after successful biometric authentication.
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
                handlePasswordError(exception)
            }
        }
    }

    /**
     * Handles errors returned by PasswordManager.
     *
     * A permanently invalidated key requires user confirmation
     * before the stored entries can be deleted.
     */
    private fun handlePasswordError(exception: Throwable) {
        if (exception is InvalidatedEncryptionKeyException) {
            _decryptedPassword.value = null
            _keyResetRequired.value = true
            _errorMessage.value =
                "Your biometric credentials have changed. " +
                        "Your saved passwords cannot be accessed."
        } else {
            _errorMessage.value =
                exception.message ?: "An unexpected error occurred."
        }
    }


    /**
     * Confirms and executes the encryption key reset.
     *
     * After a successful reset, the success callback is executed.
     *
     * @param onSuccess Action performed after a successful reset.
     */
    fun confirmKeyReset(onSuccess: () -> Unit) {
        if (_isResettingKey.value) return

        viewModelScope.launch {
            _isResettingKey.value = true

            try {
                passwordManager.resetEncryptionKey()

                _decryptedPassword.value = null
                _errorMessage.value = null
                _keyResetRequired.value = false

                // Return to the main screen after a successful reset.
                onSuccess()

            } catch (exception: Exception) {
                _errorMessage.value =
                    "Could not reset the encryption key. Please try again."

                _keyResetRequired.value = true

            } finally {
                _isResettingKey.value = false
            }
        }
    }


    /**
     * Dismisses the key reset confirmation dialog.
     *
     * No password entries or encryption keys are deleted.
     */
    fun dismissKeyResetDialog() {
        _keyResetRequired.value = false
    }

    /**
     * Hides the currently revealed password.
     */
    fun hidePassword() {
        _decryptedPassword.value = null
    }

    /**
     * Deletes a single password entry.
     */
    fun deletePassword(id: String) {
        viewModelScope.launch {
            try {
                repository.deletePassword(id)
                _errorMessage.value = null
                _decryptedPassword.value = null
            } catch (exception: Exception) {
                _errorMessage.value =
                    "Could not delete password entry."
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
