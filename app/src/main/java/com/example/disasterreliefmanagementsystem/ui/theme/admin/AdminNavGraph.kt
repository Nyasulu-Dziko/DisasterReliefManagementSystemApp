package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.example.disasterreliefmanagementsystem.navigation.AppRoute
import com.example.disasterreliefmanagementsystem.ui.admin.IncidentDetailsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.settings.SettingsScreen
import com.example.disasterreliefmanagementsystem.viewmodel.AuthViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.offline.ResourceViewModel

@Composable
fun AdminNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.AdminDashboard.route
    ) {
        // Dashboard
        composable(AdminRoutes.DASHBOARD) {
            val authViewModel: AuthViewModel = hiltViewModel()
            AdminDashboardScreen(
                navController = navController,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                },
                authViewModel = authViewModel
            )
        }

        // Users
        composable(AppRoute.ManageUsers.route) {
            ManageUsersScreen(navController, hiltViewModel())
        }

        // Volunteers
        composable(AppRoute.ManageVolunteers.route) {
            ManageVolunteersScreen(navController, hiltViewModel())
        }

        // Resources
        composable(AdminRoutes.MANAGE_RESOURCES) {
            val resourceViewModel: ResourceViewModel = hiltViewModel()
            ManageResourcesScreen(navController, resourceViewModel)
        }

        composable(
            route = "${AdminRoutes.ADD_EDIT_RESOURCE}/{resourceId?}",
            arguments = listOf(
                navArgument("resourceId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val resourceId = backStackEntry.arguments?.getString("resourceId")
            val resourceViewModel: ResourceViewModel = hiltViewModel()
            AddEditResourceScreen(navController, resourceViewModel, resourceId)
        }

        // Emergency Contacts
        composable(AppRoute.ManageEmergencyContacts.route) {
            ManageEmergencyContactsScreenAdmin(navController, hiltViewModel())
        }

        // Add/Edit Emergency Contact
        composable(
            route = "add_edit_emergency_contact/{contactId?}",
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.StringType
                    defaultValue = null
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId")
            AddEditEmergencyContactScreen(navController, contactId)
        }

        // Requests
        composable(AppRoute.ViewRequests.route) {
            AdminViewRequestsScreen(navController, hiltViewModel())
        }

        composable(
            route = "request_details/{requestId}",
            arguments = listOf(
                navArgument("requestId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
            AdminRequestDetailsScreen(navController, requestId)
        }

        // Incidents
        composable(AppRoute.ManageIncidents.route) {
            ManageIncidentsScreen(navController, hiltViewModel())
        }

        composable(
            route = "incidentDetails/{incidentId}",
            arguments = listOf(
                navArgument("incidentId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val incidentId = backStackEntry.arguments?.getString("incidentId") ?: ""
            IncidentDetailsScreen(navController, incidentId)
        }

        // Send Notifications
        composable(AdminRoutes.SEND_NOTIFICATION) {
            SendNotificationScreen(navController)
        }

        // Settings
        composable(AdminRoutes.ADMIN_SETTINGS) {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val authViewModel: AuthViewModel = hiltViewModel()
            SettingsScreen(
                navController = navController,
                authViewModel = authViewModel,
                settingsViewModel = settingsViewModel
            )
        }
    }
}
