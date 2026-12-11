
package at.fhjoanneum.passwordmanager.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import at.fhjoanneum.passwordmanager.data.model.PasswordEntry
import at.fhjoanneum.passwordmanager.ui.viewmodel.PasswordViewModel

/**
 * Displays all saved password entries.
 *
 * The screen observes password data from PasswordViewModel.
 *
 * @param viewModel ViewModel providing password entries.
 * @param onAddPassword Called when the user wants to add a new entry.
 * @param onPasswordSelected Called when an entry is selected.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordListScreen(
    viewModel: PasswordViewModel,
    onAddPassword: () -> Unit,
    onPasswordSelected: (PasswordEntry) -> Unit
) {
    val passwords by viewModel.passwords.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Password Manager")
                }
            )
        },
        floatingActionButton = {
            Button(
                onClick = onAddPassword
            ) {
                Text("Add Password")
            }
        }
    ) { innerPadding ->

        if (passwords.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No passwords saved yet.",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Add your first password to get started.",
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = passwords,
                    key = { entry -> entry.id }
                ) { entry ->

                    PasswordEntryCard(
                        entry = entry,
                        onClick = {
                            onPasswordSelected(entry)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Displays the title and username of one password entry.
 *
 * The encrypted password is never displayed in the list.
 *
 * @param entry Password entry to display.
 * @param onClick Called when the card is selected.
 */
@Composable
private fun PasswordEntryCard(
    entry: PasswordEntry,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = entry.username,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
