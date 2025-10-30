@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.disasterreliefmanagementsystem.ui.theme.user

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.disasterreliefmanagementsystem.utils.AppStrings
import com.google.firebase.auth.FirebaseAuth

@Composable
fun UserTopBar(
    selectedLanguage: String,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(AppStrings.get("Dashboard", selectedLanguage)) },
        actions = {
            // Show profile image if exists
            currentUser?.photoUrl?.let { uri ->
                IconButton(onClick = { menuExpanded = true }) {
                    // Using Coil to load Firebase Storage image
                    androidx.compose.foundation.Image(
                        painter = rememberAsyncImagePainter(uri),
                        contentDescription = "Profile Image",
                        modifier = Modifier.size(36.dp)
                    )
                }
            } ?: run {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.Dashboard, contentDescription = "Profile") // fallback icon
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(AppStrings.get("Profile", selectedLanguage)) },
                    onClick = {
                        menuExpanded = false
                        onProfileClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text(AppStrings.get("Settings", selectedLanguage)) },
                    onClick = {
                        menuExpanded = false
                        onSettingsClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text(AppStrings.get("Logout", selectedLanguage)) },
                    onClick = {
                        menuExpanded = false
                        onLogoutClick()
                    }
                )
            }
        }
    )
}
