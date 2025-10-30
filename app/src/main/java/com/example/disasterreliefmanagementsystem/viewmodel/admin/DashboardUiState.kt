package com.example.disasterreliefmanagementsystem.viewmodel.admin

data class DashboardUiState(
    val totalUsers: Int = 0,
    val totalAdmins: Int = 0,
    val totalVolunteers: Int = 0,
    val totalResources: Int = 0,
    val totalIncidents: Int = 0,
    val totalRequests: Int = 0,
    val totalEmergencyContact: Int = 0,
    val loading: Boolean = false,
    val error: String? = null
)
