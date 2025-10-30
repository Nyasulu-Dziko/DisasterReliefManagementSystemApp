@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.example.disasterreliefmanagementsystem.navigation.AppRoute
import com.example.disasterreliefmanagementsystem.ui.theme.components.DashboardCard
import com.example.disasterreliefmanagementsystem.viewmodel.AuthViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.admin.AdminDashboardViewModel

@Composable
fun AdminDashboardScreen(
    navController: NavHostController,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val isAdmin by viewModel.isAdmin.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()

    var selectedBottomItem by remember { mutableStateOf("Home") }

    // Dropdown state for filtering
    var expanded by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("All Users") }
    val roles = listOf("All Users", "Admins", "Volunteers")

    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            AdminTopBar(navController = navController, title = "Admin Dashboard", showSettings = true) {
                // Logout button in the top bar
                authViewModel.logout()
                navController.navigate(AppRoute.Login.route) {
                    popUpTo(0) { inclusive = true } // clear all previous routes
                    launchSingleTop = true
                }
            }
        },
        bottomBar = {
            AdminBottomNavBar(
                navController = navController,
                selectedItem = selectedBottomItem,
                onItemSelected = { selectedBottomItem = it }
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
            // Offline mode banner
            if (isOfflineMode) {
                item {
                    Text(
                        text = "Offline Mode: Showing cached data",
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFA000))
                            .padding(8.dp)
                    )
                }
            }

            // Role filter dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedRole,
                        onValueChange = {},
                        label = { Text("Filter by Role") },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier.menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        roles.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role) },
                                onClick = {
                                    selectedRole = role
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Role-based management buttons
            if (selectedRole == "All Users" || selectedRole == "Admins") {
                item {
                    Button(
                        onClick = { navController.navigate(AdminRoutes.MANAGE_USERS) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Manage Users")
                    }
                }
            }

            if (selectedRole == "All Users" || selectedRole == "Volunteers") {
                item {
                    Button(
                        onClick = { navController.navigate(AdminRoutes.MANAGE_VOLUNTEERS) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Manage Volunteers")
                    }
                }
            }

            // Send Notification Card
            item {
                DashboardCard(
                    title = "Send Notifications",
                    icon = Icons.Default.Notifications,
                    backgroundColor = Color(0xFFE91E63)
                ) {
                    navController.navigate(AdminRoutes.SEND_NOTIFICATION)
                }
            }

            // Incident management (Admin only)
            if (isAdmin) {
                item {
                    Button(
                        onClick = { navController.navigate(AdminRoutes.MANAGE_INCIDENTS) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Manage Incidents")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            // Dashboard statistics
            item { Text("📊 Dashboard Overview", style = MaterialTheme.typography.titleMedium) }
            item { Text("Total Users: ${uiState.totalUsers}") }
            item { Text("Total Admins: ${uiState.totalAdmins}") }
            item { Text("Total Volunteers: ${uiState.totalVolunteers}") }
            item { Text("Total Resources: ${uiState.totalResources}") }
            item { Text("Total Incidents: ${uiState.totalIncidents}") }
            item { Text("Total Requests: ${uiState.totalRequests}") }
            item { Text("Total Emergency Contacts: ${uiState.totalEmergencyContact}") }

            if (uiState.loading) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            uiState.error?.let { errorMsg ->
                item {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
