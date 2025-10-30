package com.example.disasterreliefmanagementsystem.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.disasterreliefmanagementsystem.ui.admin.IncidentDetailsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.AddEditEmergencyContactScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.AddEditResourceScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.AdminDashboardScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.AdminRequestDetailsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.AdminViewRequestsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.ManageEmergencyContactsScreenAdmin
import com.example.disasterreliefmanagementsystem.ui.theme.admin.ManageIncidentsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.ManageResourcesScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.ManageUsersScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.ManageVolunteersScreen
import com.example.disasterreliefmanagementsystem.ui.theme.admin.SendNotificationScreen
import com.example.disasterreliefmanagementsystem.ui.theme.auth.LoginScreen
import com.example.disasterreliefmanagementsystem.ui.theme.auth.RegisterScreen
import com.example.disasterreliefmanagementsystem.ui.theme.common.SplashScreen
import com.example.disasterreliefmanagementsystem.ui.theme.settings.SettingsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.EmergencyContactsScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.ProfileImageUploadScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.ReportIncidentScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.RequestHelpScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.UserDashboardScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.UserProfileScreen
import com.example.disasterreliefmanagementsystem.ui.theme.user.ViewResourcesScreen
import com.example.disasterreliefmanagementsystem.viewmodel.AuthViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.UserRole
import com.example.disasterreliefmanagementsystem.viewmodel.admin.AdminDashboardViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.offline.ResourceViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.user.UserDashboardViewModel

@Composable
fun AppNavigator(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val userRole by authViewModel.userRole.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val startDestination = when {
        isLoading || userRole == UserRole.UNKNOWN -> AppRoute.Splash.route
        currentUser == null -> AppRoute.Login.route
        currentUser != null -> when (userRole) {
            UserRole.ADMIN -> AdminRoutes.DASHBOARD
            UserRole.USER -> AppRoute.UserDashboard.route
            else -> AppRoute.Login.route
        }
        else -> AppRoute.Login.route
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // ---------- COMMON ----------
        composable(AppRoute.Splash.route) { SplashScreen(navController, authViewModel) }
        composable(AppRoute.Login.route) { LoginScreen(navController, authViewModel) }
        composable(AppRoute.Register.route) { RegisterScreen(navController, authViewModel) }

        // ---------- ADMIN ----------
        composable(AdminRoutes.DASHBOARD) { backStackEntry ->
            val adminAuthViewModel: AuthViewModel = hiltViewModel(backStackEntry)
            val adminDashboardViewModel: AdminDashboardViewModel = hiltViewModel(backStackEntry)

            AdminDashboardScreen(
                navController = navController,
                onLogout = {
                    adminAuthViewModel.logout()
                    navController.navigate(AppRoute.Login.route) { popUpTo(0) }
                },
                authViewModel = adminAuthViewModel,
                viewModel = adminDashboardViewModel
            )
        }

        composable(AdminRoutes.MANAGE_USERS) { backStackEntry ->
            ManageUsersScreen(navController, hiltViewModel(backStackEntry))
        }
        composable(AdminRoutes.MANAGE_VOLUNTEERS) { backStackEntry ->
            ManageVolunteersScreen(navController, hiltViewModel(backStackEntry))
        }
        composable(AdminRoutes.MANAGE_RESOURCES) { backStackEntry ->
            ManageResourcesScreen(navController, hiltViewModel(backStackEntry))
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

        composable(AdminRoutes.MANAGE_INCIDENTS) { backStackEntry ->
            ManageIncidentsScreen(navController, hiltViewModel(backStackEntry))
        }

        composable(
            route = AdminRoutes.INCIDENT_DETAILS,
            arguments = listOf(navArgument("incidentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val incidentId = backStackEntry.arguments?.getString("incidentId") ?: ""
            IncidentDetailsScreen(navController, incidentId)
        }

        composable(AdminRoutes.MANAGE_EMERGENCY_CONTACTS) { backStackEntry ->
            ManageEmergencyContactsScreenAdmin(navController, hiltViewModel(backStackEntry))
        }

        composable(
            route = AdminRoutes.ADD_EDIT_EMERGENCY_CONTACT,
            arguments = listOf(navArgument("contactId") {
                type = NavType.StringType
                defaultValue = null
                nullable = true
            })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId")
            AddEditEmergencyContactScreen(navController, contactId)
        }

        composable(AdminRoutes.VIEW_REQUESTS) { backStackEntry ->
            AdminViewRequestsScreen(navController, hiltViewModel(backStackEntry))
        }

        composable(
            route = AdminRoutes.REQUEST_DETAILS,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
            AdminRequestDetailsScreen(navController, requestId)
        }

        composable(AdminRoutes.SEND_NOTIFICATION) { SendNotificationScreen(navController) }

        composable(AdminRoutes.ADMIN_SETTINGS) { backStackEntry ->
            val settingsViewModel: SettingsViewModel = hiltViewModel(backStackEntry)
            SettingsScreen(navController, authViewModel, settingsViewModel)
        }

        // ---------- USER ----------
        composable(AppRoute.UserDashboard.route) { backStackEntry ->
            val userDashboardViewModel: UserDashboardViewModel = hiltViewModel(backStackEntry)
            val settingsViewModel: SettingsViewModel = hiltViewModel(backStackEntry)

            UserDashboardScreen(
                navController = navController,
                settingsViewModel = settingsViewModel,
                viewModel = userDashboardViewModel
            )
        }

        composable(AppRoute.EmergencyContacts.route) { backStackEntry ->
            EmergencyContactsScreen(navController, hiltViewModel(backStackEntry))
        }
        composable(AppRoute.ReportIncident.route) { backStackEntry ->
            ReportIncidentScreen(navController, hiltViewModel(backStackEntry))
        }
        composable(AppRoute.RequestHelp.route) { backStackEntry ->
            RequestHelpScreen(navController, hiltViewModel(backStackEntry))
        }
        composable(AppRoute.ViewResources.route) { backStackEntry ->
            ViewResourcesScreen(navController, hiltViewModel(backStackEntry), navController.context())
        }
        composable(AppRoute.UserProfile.route) { backStackEntry ->
            UserProfileScreen(navController, hiltViewModel(backStackEntry))
        }
        composable(AppRoute.UserSettings.route) { backStackEntry ->
            val settingsViewModel: SettingsViewModel = hiltViewModel(backStackEntry)
            SettingsScreen(navController, authViewModel, settingsViewModel)
        }
        composable("profile_upload") { ProfileImageUploadScreen() }
    }
}

// Extension to get Context from NavHostController
fun NavHostController.context(): Context = this.context
