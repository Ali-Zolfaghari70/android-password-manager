
package at.fhjoanneum.passwordmanager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import at.fhjoanneum.passwordmanager.ui.theme.PasswordManagerTheme

/**
 * Main activity of the Password Manager application.
 *
 * FragmentActivity is required for Android BiometricPrompt.
 */
class MainActivity : FragmentActivity() {

    /**
     * Initializes the activity and sets up the Compose UI.
     *
     * @param savedInstanceState Previously saved activity state.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PasswordManagerTheme {
                // Password Manager screens will be connected here.
            }
        }
    }
}
