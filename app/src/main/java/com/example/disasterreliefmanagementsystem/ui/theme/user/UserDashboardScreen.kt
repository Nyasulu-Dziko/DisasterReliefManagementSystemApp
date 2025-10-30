@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.disasterreliefmanagementsystem.navigation.AppRoute
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.user.UserDashboardViewModel

@Composable
fun UserDashboardScreen(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    viewModel: UserDashboardViewModel = hiltViewModel()
) {
    var selectedBottomItem by remember { mutableStateOf("Home") }
    val listState = rememberLazyListState()
    val uiState by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            UserTopBar(
                title = "User Dashboard",
                showSettings = true,
                onSettingsClick = { navController.navigate(AppRoute.UserSettings.route) }
            )
        },
        bottomBar = {
            UserBottomNavBar(
                selectedItem = selectedBottomItem,
                onItemSelected = { selectedBottomItem = it },
                navController = navController
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedBottomItem) {
                "Home" -> {
                    item { Text("Welcome to your Dashboard!", style = MaterialTheme.typography.titleMedium) }

                    item {
                        Button(
                            onClick = { navController.navigate(AppRoute.ReportIncident.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Report an Incident") }
                    }

                    item {
                        Button(
                            onClick = { navController.navigate(AppRoute.RequestHelp.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Request Help") }
                    }

                    item {
                        Button(
                            onClick = { navController.navigate(AppRoute.ViewResources.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("View Resources") }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }

                    // Dashboard Overview
                    item {
                        Text("📊 Dashboard Overview", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Total Incidents Reported: ${uiState.totalIncidents}")
                        Text("Total Resources: ${uiState.totalResources}")
                        Text("Total Requests Made: ${uiState.totalRequests}")
                        Text("Total Emergency Contacts: ${uiState.totalEmergencyContacts}")
                    }

                    if (isLoading) {
                        item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    }
                }

                "Profile" -> {
                    item { Text("Your Profile", style = MaterialTheme.typography.titleMedium) }
                    item {
                        Button(
                            onClick = { navController.navigate(AppRoute.UserProfile.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("View / Edit Profile") }
                    }
                }

                "Requests" -> {
                    item { Text("Your Requests", style = MaterialTheme.typography.titleMedium) }
                    item {
                        Button(
                            onClick = { navController.navigate(AppRoute.EmergencyContacts.route) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Emergency Contacts") }
                    }
                }
            }
        }
    }
}

@Composable
fun UserTopBar(
    title: String,
    showSettings: Boolean = false,
    onSettingsClick: () -> Unit = {}
) {
    TopAppBar(
        title = { Text(text = title) },
        actions = {
            if (showSettings) {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        }
    )
}

@Composable
fun UserBottomNavBar(
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    navController: NavHostController
) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = selectedItem == "Home",
            onClick = { onItemSelected("Home") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Requests") },
            label = { Text("Requests") },
            selected = selectedItem == "Requests",
            onClick = { onItemSelected("Requests") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = selectedItem == "Profile",
            onClick = { onItemSelected("Profile") }
        )
    }
}
