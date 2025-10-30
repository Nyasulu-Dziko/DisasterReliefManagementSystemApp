package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

/**
 * Admin Bottom Navigation Bar
 */
@Composable
fun AdminBottomNavBar(
    navController: NavController,
    scrollUp: Boolean = true,
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem("Home", "admin_dashboard", Icons.Default.Home),
        BottomNavItem("Resources", "manage_resources", Icons.Default.Inventory),
        BottomNavItem("Requests", "view_requests", Icons.Default.List),
        BottomNavItem("Incidents", "manage_report_incidents", Icons.Default.Report),
        BottomNavItem("Contacts", "manage_emergency_contacts", Icons.Default.Call)
    )

    val isDarkTheme = isSystemInDarkTheme()
    val containerColor = if (isDarkTheme)
        MaterialTheme.colorScheme.surfaceContainerHigh
    else
        MaterialTheme.colorScheme.surface

    val offsetY by animateFloatAsState(targetValue = if (scrollUp) 0f else 80f)

    NavigationBar(
        containerColor = containerColor,
        modifier = Modifier.offset(y = offsetY.dp)
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            val selected = currentRoute?.startsWith(item.route) == true
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = selected,
                onClick = {
                    onItemSelected(item.label)
                    navController.navigate(item.route) {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

/**
 * Data class for Bottom Navigation items
 */
data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)
