package com.example.disasterreliefmanagementsystem.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object AdminDashboard : Screen("admin_dashboard")
    object UserDashboard : Screen("user_dashboard")
    object AdminUsers : Screen("admin_users")
    object UserReportIncident : Screen("user_report_incident")
    object UserEmergencyContacts : Screen("user_emergency_contacts")
    object UserProfile : Screen("user_profile")
}
