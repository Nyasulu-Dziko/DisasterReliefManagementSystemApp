@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.disasterreliefmanagementsystem.navigation.UserRoutes
import com.example.disasterreliefmanagementsystem.utils.AppStrings
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel

sealed class UserBottomNavItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
) {
    object Dashboard : UserBottomNavItem(UserRoutes.DASHBOARD, "Dashboard", { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") })
    object Requests : UserBottomNavItem(UserRoutes.REQUEST_HELP, "Requests", { Icon(Icons.Default.Help, contentDescription = "Requests") })
    object Resources : UserBottomNavItem(UserRoutes.VIEW_RESOURCES, "Resources", { Icon(Icons.Default.LocationOn, contentDescription = "Resources") })
    object Contacts : UserBottomNavItem(UserRoutes.EMERGENCY_CONTACTS, "Contacts", { Icon(Icons.Default.Contacts, contentDescription = "Contacts") })
    object Profile : UserBottomNavItem(UserRoutes.PROFILE, "Profile", { Icon(Icons.Default.Person, contentDescription = "Profile") })
    object Settings : UserBottomNavItem(UserRoutes.SETTINGS, "Settings", { Icon(Icons.Default.Settings, contentDescription = "Settings") })
}

@Composable
fun UserScreenScaffold(
    navController: NavHostController,
    content: @Composable () -> Unit,
    currentScreen: String,
    settingsViewModel: SettingsViewModel
) {
    val language by settingsViewModel.selectedLanguage.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = getTopBarTitle(currentScreen, language)) }) },
        bottomBar = {
            val items = listOf(
                UserBottomNavItem.Dashboard,
                UserBottomNavItem.Requests,
                UserBottomNavItem.Resources,
                UserBottomNavItem.Contacts,
                UserBottomNavItem.Profile,
                UserBottomNavItem.Settings
            )

            NavigationBar {
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentScreen == item.route,
                        onClick = {
                            if (currentScreen != item.route) navController.navigate(item.route)
                        },
                        label = { Text(AppStrings.get(item.label, language)) },
                        icon = item.icon // ✅ pass the composable lambda
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            content()
        }
    }
}

private fun getTopBarTitle(currentScreen: String, language: String): String {
    return when (currentScreen) {
        UserRoutes.DASHBOARD -> AppStrings.get("User Dashboard", language)
        UserRoutes.REQUEST_HELP -> AppStrings.get("Request Help", language)
        UserRoutes.REPORT_INCIDENT -> AppStrings.get("Report Incident", language)
        UserRoutes.VIEW_RESOURCES -> AppStrings.get("View Resources", language)
        UserRoutes.EMERGENCY_CONTACTS -> AppStrings.get("Emergency Contacts", language)
        UserRoutes.PROFILE -> AppStrings.get("Profile", language)
        UserRoutes.SETTINGS -> AppStrings.get("Settings", language)
        else -> ""
    }
}
