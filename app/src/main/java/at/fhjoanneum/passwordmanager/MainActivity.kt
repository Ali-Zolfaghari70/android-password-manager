
package at.fhjoanneum.passwordmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import at.fhjoanneum.passwordmanager.ui.screens.AddPasswordScreen
import at.fhjoanneum.passwordmanager.ui.screens.PasswordDetailScreen
import at.fhjoanneum.passwordmanager.ui.screens.PasswordListScreen
import at.fhjoanneum.passwordmanager.ui.theme.PasswordManagerTheme
import at.fhjoanneum.passwordmanager.ui.viewmodel.PasswordViewModel
import at.fhjoanneum.passwordmanager.ui.viewmodel.PasswordViewModelFactory

/**
 * Main activity of the Password Manager application.
 *
 * FragmentActivity is required for Android BiometricPrompt.
 */
class MainActivity : FragmentActivity() {

    /**
     * Creates the PasswordViewModel using application dependencies.
     */
    private val passwordViewModel: PasswordViewModel by viewModels {
        val app = application as PasswordApplication

        PasswordViewModelFactory(
            repository = app.passwordRepository,
            passwordManager = app.passwordManager
        )
    }

    /**
     * Initializes the activity and configures screen navigation.
     *
     * @param savedInstanceState Previously saved activity state.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PasswordManagerTheme {

                val navController = rememberNavController()

                // Keeps the selected entry while navigating to its details.
                val selectedEntry = remember {
                    mutableStateOf<PasswordEntry?>(null)
                }

                NavHost(
                    navController = navController,
                    startDestination = "password_list"
                ) {

                    /**
                     * Displays all saved password entries.
                     */
                    composable("password_list") {
                        PasswordListScreen(
                            viewModel = passwordViewModel,
                            onAddPassword = {
                                navController.navigate("add_password")
                            },
                            onPasswordSelected = { entry ->
                                selectedEntry.value = entry
                                navController.navigate("password_detail")
                            }
                        )
                    }

                    /**
                     * Displays the form for creating a new password.
                     */
                    composable("add_password") {
                        AddPasswordScreen(
                            onSave = { title, username, password ->
                                passwordViewModel.savePassword(
                                    activity = this@MainActivity,
                                    title = title,
                                    username = username,
                                    password = password,
                                    onSuccess = {
                                        navController.popBackStack()
                                    }
                                )
                            },
                            onCancel = {
                                navController.popBackStack()
                            }
                        )
                    }

                    /**
                     * Displays the details of the selected password.
                     */
                    composable("password_detail") {
                        val entry = selectedEntry.value

                        if (entry != null) {
                            val decryptedPassword by
                            passwordViewModel.decryptedPassword
                                .collectAsStateWithLifecycle()

                            // Clear the decrypted password when leaving this screen.
                            DisposableEffect(entry.id) {
                                onDispose {
                                    passwordViewModel.hidePassword()
                                }
                            }

                            PasswordDetailScreen(
                                entry = entry,
                                decryptedPassword = decryptedPassword,
                                onRevealPassword = {
                                    passwordViewModel.revealPassword(
                                        activity = this@MainActivity,
                                        entry = entry
                                    )
                                },
                                onHidePassword = {
                                    passwordViewModel.hidePassword()
                                },
                                onDelete = {
                                    passwordViewModel.deletePassword(entry.id)
                                    navController.popBackStack()
                                },
                                onBack = {
                                    passwordViewModel.hidePassword()
                                    navController.popBackStack()
                                }
                            )
                        } else {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
