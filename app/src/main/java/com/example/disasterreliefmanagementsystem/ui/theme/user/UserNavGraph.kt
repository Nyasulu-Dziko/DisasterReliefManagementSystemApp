package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.disasterreliefmanagementsystem.navigation.AppRoute
import com.example.disasterreliefmanagementsystem.ui.theme.settings.SettingsScreen

@Composable
fun UserNavGraph(navController: NavHostController) {
    val context: Context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = AppRoute.UserDashboard.route
    ) {
        composable(AppRoute.UserDashboard.route) {
            UserDashboardScreen(navController, hiltViewModel())
        }

        composable(AppRoute.EmergencyContacts.route) {
            EmergencyContactsScreen(navController, hiltViewModel())
        }

        composable(AppRoute.ReportIncident.route) {
            ReportIncidentScreen(navController, hiltViewModel())
        }

        composable(AppRoute.RequestHelp.route) {
            RequestHelpScreen(navController, hiltViewModel())
        }

        composable(AppRoute.ViewResources.route) {
            ViewResourcesScreen(navController, hiltViewModel(), context)
        }

        composable(AppRoute.UserProfile.route) {
            UserProfileScreen(navController, hiltViewModel())
        }

        composable(AppRoute.UserSettings.route) {
            SettingsScreen(navController, hiltViewModel())
        }
        composable("profile_upload") {
            ProfileImageUploadScreen()
        }
    }
}
