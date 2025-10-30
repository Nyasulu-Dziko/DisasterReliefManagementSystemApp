package com.example.disasterreliefmanagementsystem.navigation

sealed class AppRoute(val route: String) {

    // Common
    object Splash : AppRoute("splash")
    object Login : AppRoute("login")
    object Register : AppRoute("register")
    object Settings : AppRoute("settings")

    // Admin
    object AdminDashboard : AppRoute("admin_dashboard")
    object ManageUsers : AppRoute("manage_users")
    object ManageVolunteers : AppRoute("manage_volunteers")
    object ManageResources : AppRoute("manage_resources")
    object AddEditResource : AppRoute("add_edit_resource/{resourceId?}") {
        fun create(resourceId: String? = null) =
            if (resourceId == null) "add_edit_resource" else "add_edit_resource/$resourceId"
    }

    object ManageEmergencyContacts : AppRoute("manage_emergency_contacts")
    object AddEditEmergencyContact : AppRoute("add_edit_emergency_contact/{contactId?}") {
        fun create(contactId: String? = null) =
            if (contactId == null) "add_edit_emergency_contact" else "add_edit_emergency_contact/$contactId"
    }

    object ViewRequests : AppRoute("view_requests")
    object RequestDetails : AppRoute("request_details/{requestId}") {
        fun create(requestId: String) = "request_details/$requestId"
    }

    object ManageIncidents : AppRoute("manage_incidents")
    object IncidentDetails : AppRoute("incidentDetails/{incidentId}") {
        fun create(incidentId: String) = "incidentDetails/$incidentId"
    }

    // User
    object UserDashboard : AppRoute("user_dashboard")
    object EmergencyContacts : AppRoute("emergency_contacts")
    object ReportIncident : AppRoute("report_incident")
    object RequestHelp : AppRoute("request_help")
    object ViewResources : AppRoute("view_resources")
    object UserProfile : AppRoute("user_profile")
    object UserSettings : AppRoute("user_settings")
}
