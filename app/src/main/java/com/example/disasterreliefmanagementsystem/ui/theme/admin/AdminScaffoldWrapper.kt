@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

@Composable
fun AdminScaffoldWrapper(
    navController: NavController,
    title: String = "Admin Dashboard",
    modifier: Modifier = Modifier.fillMaxSize(),
    scrollUp: Boolean,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    showSettings: Boolean = false,
    onSettingsClick: (() -> Unit)? = null,
    content: @Composable (Modifier) -> Unit  // <-- Add this
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    if (showSettings) {
                        IconButton(onClick = { navController.navigate("admin_settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomNavBar(
                navController = navController,
                scrollUp = scrollUp,
                selectedItem = selectedItem,
                onItemSelected = onItemSelected
            )
        }
    ) { padding ->
        content(Modifier.padding(padding))  // Now this works
    }
}
