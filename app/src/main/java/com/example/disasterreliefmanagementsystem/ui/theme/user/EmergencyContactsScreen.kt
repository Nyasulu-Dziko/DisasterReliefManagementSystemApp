@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.utils.AppStrings
import com.example.disasterreliefmanagementsystem.viewmodel.admin.ManageEmergencyContactsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@SuppressLint("MissingPermission")
@Composable
fun EmergencyContactsScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    viewModel: ManageEmergencyContactsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val contacts by viewModel.contacts.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val scope = rememberCoroutineScope()

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val language by settingsViewModel.selectedLanguage.collectAsState()

    // Locations for dropdown filter
    val locations = remember(contacts) { contacts.map { it.location }.distinct().sorted() }
    var selectedLocation by remember { mutableStateOf(AppStrings.get("All", language)) }
    var expanded by remember { mutableStateOf(false) }

    val filteredContacts = if (selectedLocation == AppStrings.get("All", language)) contacts
    else contacts.filter { it.location == selectedLocation }

    LaunchedEffect(contacts) {
        if (locations.isNotEmpty() &&
            (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    scope.launch {
                        try {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            val addresses = withContext(Dispatchers.IO) {
                                geocoder.getFromLocation(location.latitude, location.longitude, 1)
                            }
                            val userLocality = addresses?.firstOrNull()?.locality
                                ?: addresses?.firstOrNull()?.subAdminArea
                            userLocality?.let { loc ->
                                if (locations.contains(loc)) selectedLocation = loc
                            }
                        } catch (_: Exception) {}
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(AppStrings.get("Emergency Contacts", language)) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Location Filter Dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                TextField(
                    readOnly = true,
                    value = selectedLocation,
                    onValueChange = {},
                    label = { Text(AppStrings.get("Filter by Location", language)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(AppStrings.get("All", language)) },
                        onClick = { selectedLocation = AppStrings.get("All", language); expanded = false }
                    )
                    locations.forEach { loc ->
                        DropdownMenuItem(text = { Text(loc) }, onClick = { selectedLocation = loc; expanded = false })
                    }
                }
            }

            // Contact List
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    filteredContacts.isEmpty() && error.isEmpty() -> Text(
                        text = AppStrings.get("No emergency contacts for location", language)
                            .replace("{location}", selectedLocation),
                        modifier = Modifier.align(Alignment.Center)
                    )
                    error.isNotEmpty() -> Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredContacts) { contact ->
                            EmergencyContactCard(contact, language, context)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyContactCard(
    contact: com.example.disasterreliefmanagementsystem.model.EmergencyContact,
    language: String,
    context: android.content.Context
) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = contact.name ?: "", style = MaterialTheme.typography.titleMedium)
            Text(text = "📍 ${contact.location ?: ""}")
            Text(text = "📞 ${contact.phone ?: ""}")

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL).apply { data = Uri.parse("tel:${contact.phone}") })
                }) { Icon(Icons.Default.Phone, contentDescription = AppStrings.get("Call", language)) }

                IconButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_SENDTO).apply { data = Uri.parse("smsto:${contact.phone}") })
                }) { Icon(Icons.Default.Message, contentDescription = AppStrings.get("Send SMS", language)) }
            }
        }
    }
}
