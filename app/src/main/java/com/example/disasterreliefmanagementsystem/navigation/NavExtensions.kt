package com.example.disasterreliefmanagementsystem.navigation

import androidx.navigation.NavController

fun NavController.navigateToAddEditResource() {
    navigate(AdminRoutes.ADD_EDIT_RESOURCE)
}
fun NavController.navigateToAddEditContact(contactId: String? = null) {
    if (contactId != null)
        navigate("add_edit_emergency_contact/$contactId")
    else
        navigate("add_edit_emergency_contact")
}


