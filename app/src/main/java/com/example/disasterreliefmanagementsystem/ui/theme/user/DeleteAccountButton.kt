package com.example.disasterreliefmanagementsystem.ui.theme.user

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.viewmodel.UserProfileViewModel

@Composable
fun DeleteAccountButton(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel,
    currentUserEmail: String
) {
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    Column {
        Button(
            onClick = { showPasswordDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Delete Account", color = MaterialTheme.colorScheme.onError)
        }

        message?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        // Password dialog for re-authentication
        if (showPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showPasswordDialog = false },
                title = { Text("Confirm Password") },
                text = {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        // Reauthenticate
                        userProfileViewModel.reauthenticateUser(
                            email = currentUserEmail,
                            password = passwordInput
                        ) { success, error ->
                            if (success) {
                                // Delete account
                                userProfileViewModel.deleteAccount { _, deleteError ->
                                    if (deleteError != null) {
                                        message = deleteError
                                    } else {
                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            } else {
                                message = error
                            }
                        }
                        showPasswordDialog = false
                        passwordInput = ""
                    }) {
                        Text("Confirm", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPasswordDialog = false }) {
                        Text("Cancel")
                    }
                },
                properties = DialogProperties(dismissOnClickOutside = false)
            )
        }
    }
}
