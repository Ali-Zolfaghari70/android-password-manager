
package at.fhjoanneum.passwordmanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry

/**
 * Displays the details of a selected password entry.
 *
 * The plaintext password is displayed only after successful
 * biometric authentication and decryption.
 *
 * @param entry Selected password entry.
 * @param decryptedPassword Decrypted password, or null when hidden.
 * @param onRevealPassword Called when the user requests password access.
 * @param onHidePassword Called when the user hides the password.
 * @param onDelete Called when the user requests deletion.
 * @param onBack Called when the user returns to the previous screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordDetailScreen(
    entry: PasswordEntry,
    decryptedPassword: String?,
    onRevealPassword: () -> Unit,
    onHidePassword: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Password Details") },
                navigationIcon = {
                    OutlinedButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Account",
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Username",
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = entry.username,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Password",
                style = MaterialTheme.typography.labelLarge
            )

            if (decryptedPassword == null) {
                Text(
                    text = "••••••••",
                    style = MaterialTheme.typography.bodyLarge
                )

                Button(
                    onClick = onRevealPassword,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Show Password")
                }
            } else {
                Text(
                    text = decryptedPassword,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = FontFamily.Monospace
                )

                OutlinedButton(
                    onClick = onHidePassword,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hide Password")
                }
            }

            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Password")
            }
        }
    }
}
