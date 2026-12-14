
package at.fhjoanneum.passwordmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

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

                val selectedEntry = remember {
                    mutableStateOf<PasswordEntry?>(null)
                }

                // Observe whether the encryption key requires a reset.
                val keyResetRequired by
                passwordViewModel.keyResetRequired
                    .collectAsStateWithLifecycle()


                val isResettingKey by
                passwordViewModel.isResettingKey
                    .collectAsStateWithLifecycle()

                // Show a confirmation dialog when the key is invalidated.
                if (keyResetRequired) {
                    AlertDialog(
                        onDismissRequest = {
                            passwordViewModel.dismissKeyResetDialog()
                        },
                        title = {
                            Text("Encryption Key Invalidated")
                        },
                        text = {
                            Text(
                                "Your biometric credentials have changed. " +
                                        "Your saved passwords can no longer be " +
                                        "decrypted with the previous key.\n\n" +
                                        "If you continue, all saved password entries " +
                                        "will be permanently deleted and a new " +
                                        "encryption key will be created.\n\n" +
                                        "This action cannot be undone."
                            )
                        },

                        confirmButton = {
                            TextButton(
                                enabled = !isResettingKey,
                                onClick = {
                                    passwordViewModel.confirmKeyReset {
                                        navController.popBackStack(
                                            route = "password_list",
                                            inclusive = false
                                        )
                                    }
                                }
                            ) {
                                Text(
                                    if (isResettingKey) "Resetting..." else "Reset"
                                )
                            }
                        },

                        dismissButton = {
                            TextButton(
                                onClick = {
                                    passwordViewModel.dismissKeyResetDialog()
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = "password_list",
                    modifier = Modifier.semantics {
                        contentDescription = TestFlag.getFlag()
                    }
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
