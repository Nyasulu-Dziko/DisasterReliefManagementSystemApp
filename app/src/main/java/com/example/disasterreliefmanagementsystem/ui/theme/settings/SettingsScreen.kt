package com.example.disasterreliefmanagementsystem.ui.theme.settings

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.example.disasterreliefmanagementsystem.navigation.UserRoutes
import com.example.disasterreliefmanagementsystem.viewmodel.AuthViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.UserRole
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // Collect all flows
    val isDarkTheme by settingsViewModel.isDarkTheme.collectAsState(initial = false)
    val selectedLanguage by settingsViewModel.selectedLanguage.collectAsState(initial = "English")
    val notificationsEnabled by settingsViewModel.notificationsEnabled.collectAsState(initial = true)

    val user = FirebaseAuth.getInstance().currentUser
    val userRole by authViewModel.userRole.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = {
                        when (userRole) {
                            UserRole.ADMIN -> navController.navigate(AdminRoutes.DASHBOARD) {
                                popUpTo(AdminRoutes.ADMIN_SETTINGS) { inclusive = true }
                            }
                            UserRole.USER -> navController.navigate(UserRoutes.DASHBOARD) {
                                popUpTo(UserRoutes.SETTINGS) { inclusive = true }
                            }
                            else -> navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // ---------------- Profile Section ----------------
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = rememberAsyncImagePainter(user?.photoUrl),
                    contentDescription = null,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(user?.displayName ?: "Anonymous", fontWeight = FontWeight.Bold)
                    Text(user?.email ?: "No email linked")
                    Text(
                        "Edit Profile",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            Toast.makeText(
                                context,
                                "Edit Profile coming soon!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }

            Divider()

            // ---------------- Theme Toggle ----------------
            SettingItem(
                icon = Icons.Default.DarkMode,
                title = "Dark Mode",
                description = if (isDarkTheme) "Enabled" else "Disabled",
                onClick = { settingsViewModel.toggleTheme() }
            )

            // ---------------- Language ----------------
            SettingItem(
                icon = Icons.Default.Language,
                title = "Language",
                description = selectedLanguage,
                onClick = {
                    val newLang = if (selectedLanguage == "English") "Spanish" else "English"
                    settingsViewModel.setLanguage(newLang)
                    Toast.makeText(context, "Language changed to $newLang", Toast.LENGTH_SHORT).show()
                }
            )

            // ---------------- Notifications ----------------
            SettingItem(
                icon = Icons.Default.Notifications,
                title = "Notifications",
                description = if (notificationsEnabled) "Enabled" else "Disabled",
                onClick = { settingsViewModel.toggleNotifications() }
            )

            Divider()

            // ---------------- Logout ----------------
            SettingItem(
                icon = Icons.Default.Logout,
                title = "Logout",
                description = "Sign out from this account",
                onClick = {
                    FirebaseAuth.getInstance().signOut()
                    when (userRole) {
                        UserRole.ADMIN -> navController.navigate("login") {
                            popUpTo(AdminRoutes.DASHBOARD) { inclusive = true }
                        }
                        UserRole.USER -> navController.navigate("login") {
                            popUpTo(UserRoutes.DASHBOARD) { inclusive = true }
                        }
                        else -> navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
    }
}

@Composable
fun SettingItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.Medium)
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
    }
}
