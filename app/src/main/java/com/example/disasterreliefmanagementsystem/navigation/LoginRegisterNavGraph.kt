package com.example.disasterreliefmanagementsystem.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.disasterreliefmanagementsystem.ui.theme.auth.LoginScreen
import com.example.disasterreliefmanagementsystem.ui.theme.auth.RegisterScreen
import com.example.disasterreliefmanagementsystem.viewmodel.AuthViewModel

@Composable
fun LoginRegisterNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(navController, authViewModel)
        }

        composable("register") {
            RegisterScreen(navController, authViewModel)
        }
    }
}
