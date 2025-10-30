package com.example.disasterreliefmanagementsystem.navigation

object AdminRoutes {

    // ---------- DASHBOARD ----------
    const val DASHBOARD = "admin_dashboard"

    // ---------- AUTH ----------
    const val LOGIN = "login"

    // ---------- RESOURCES ----------
    const val MANAGE_RESOURCES = "manage_resources"
    const val ADD_EDIT_RESOURCE = "add_edit_resource" // Nav argument optional

    // Helper function to create route for optional resourceId
    fun addEditResourceRoute(resourceId: String? = null): String =
        if (resourceId.isNullOrEmpty()) "add_edit_resource" else "add_edit_resource/$resourceId"

    // ---------- EMERGENCY CONTACTS ----------
    const val MANAGE_EMERGENCY_CONTACTS = "manage_emergency_contacts"
    const val ADD_EDIT_EMERGENCY_CONTACT = "add_edit_emergency_contact/{contactId?}"

    fun addEditEmergencyContactRoute(contactId: String? = null): String =
        if (contactId.isNullOrEmpty()) "add_edit_emergency_contact" else "add_edit_emergency_contact/$contactId"

    // ---------- REQUESTS ----------
    const val VIEW_REQUESTS = "view_requests"
    const val REQUEST_DETAILS = "request_details/{requestId}"

    fun requestDetailsRoute(requestId: String): String = "request_details/$requestId"

    // ---------- INCIDENTS ----------
    const val MANAGE_INCIDENTS = "manage_incidents"
    const val INCIDENT_DETAILS = "incident_details/{incidentId}"

    fun incidentDetailsRoute(incidentId: String): String = "incident_details/$incidentId"

    // ---------- USERS & VOLUNTEERS ----------
    const val MANAGE_USERS = "manage_users"
    const val MANAGE_VOLUNTEERS = "manage_volunteers"

    // ---------- SETTINGS ----------
    const val ADMIN_SETTINGS = "admin_settings"

    // ---------- NOTIFICATIONS ----------
    const val SEND_NOTIFICATION = "send_notification"
}
