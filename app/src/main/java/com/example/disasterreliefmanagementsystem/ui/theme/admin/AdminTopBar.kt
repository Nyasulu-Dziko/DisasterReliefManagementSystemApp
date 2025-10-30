@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes

@Composable
fun AdminTopBar(
    navController: NavController,
    title: String,
    showSettings: Boolean = false,
    showLogout: Boolean = false,
    onLogout: (() -> Unit)? = null
) {
    TopAppBar(
        title = { Text(text = title) },
        actions = {
            if (showSettings) {
                IconButton(
                    onClick = { navController.navigate(AdminRoutes.ADMIN_SETTINGS) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings"
                    )
                }
            }

            if (showLogout && onLogout != null) {
                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout"
                    )
                }
            }
        }
    )
}
