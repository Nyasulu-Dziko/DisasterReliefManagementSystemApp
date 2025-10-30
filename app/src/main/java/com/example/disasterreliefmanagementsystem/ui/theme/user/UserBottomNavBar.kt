@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.disasterreliefmanagementsystem.ui.theme.user

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.disasterreliefmanagementsystem.navigation.AppRoute

@Composable
fun UserBottomNavBar(
    navController: NavController,
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        val items = listOf(
            BottomNavItem("Dashboard", Icons.Default.Home, AppRoute.UserDashboard.route),
            BottomNavItem("Resources", Icons.Default.List, AppRoute.ViewResources.route),
            BottomNavItem("Requests", Icons.Default.LocalHospital, AppRoute.RequestHelp.route),
            BottomNavItem("Contacts", Icons.Default.Phone, AppRoute.EmergencyContacts.route)
        )

        items.forEach { item ->
            NavigationBarItem(
                selected = selectedItem == item.route,
                onClick = {
                    onItemSelected(item.route)
                    navController.navigate(item.route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(AppRoute.UserDashboard.route)
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) }
            )
        }
    }
}

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)
