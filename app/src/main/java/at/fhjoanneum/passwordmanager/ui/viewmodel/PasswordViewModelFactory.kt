
package at.fhjoanneum.passwordmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository
import at.fhjoanneum.passwordmanager.security.PasswordManager

/**
 * Factory responsible for creating PasswordViewModel instances.
 *
 * It provides the repository and password manager
 * required by PasswordViewModel.
 *
 * @property repository Repository used by PasswordViewModel.
 * @property passwordManager Handles encryption and biometric authentication.
 */
class PasswordViewModelFactory(
    private val repository: PasswordRepository,
    private val passwordManager: PasswordManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PasswordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PasswordViewModel(
                repository = repository,
                passwordManager = passwordManager
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
