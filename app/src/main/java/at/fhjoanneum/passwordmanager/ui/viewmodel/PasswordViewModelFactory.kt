
package at.fhjoanneum.passwordmanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import at.fhjoanneum.passwordmanager.data.repository.PasswordRepository

/**
 * Factory responsible for creating PasswordViewModel instances.
 *
 * It provides the PasswordRepository required by the ViewModel.
 *
 * @property repository Repository used by PasswordViewModel.
 */
class PasswordViewModelFactory(
    private val repository: PasswordRepository
) : ViewModelProvider.Factory {

    /**
     * Creates a new ViewModel instance.
     *
     * @param modelClass Class of the requested ViewModel.
     * @return Created ViewModel instance.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PasswordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PasswordViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
