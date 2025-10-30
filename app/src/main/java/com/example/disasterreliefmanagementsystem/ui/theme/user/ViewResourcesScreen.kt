@file:OptIn(ExperimentalMaterial3Api::class, com.google.accompanist.permissions.ExperimentalPermissionsApi::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.Manifest
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.utils.AppStrings
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.user.ViewResourcesViewModel
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

data class ResourceItem(
    val id: String,
    val name: String,
    val type: String,
    val quantity: Int,
    val latitude: Double?,
    val longitude: Double?
)

@Composable
fun ViewResourcesScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    context: Context,
    viewModel: ViewResourcesViewModel = hiltViewModel()
) {
    val language: String by settingsViewModel.selectedLanguage.collectAsState(initial = "English")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = AppStrings.get("Resources", language))
        val db: FirebaseFirestore = Firebase.firestore

        var resources by remember { mutableStateOf(listOf<ResourceItem>()) }
        var selectedResource by remember { mutableStateOf<ResourceItem?>(null) }
        var userLocation by remember { mutableStateOf<LatLng?>(null) }

        val fusedLocationClient: FusedLocationProviderClient =
            remember { LocationServices.getFusedLocationProviderClient(context) }

        // Location permission
        val locationPermissionState =
            rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

        LaunchedEffect(Unit) {
            locationPermissionState.launchPermissionRequest()
            if (locationPermissionState.status.isGranted) {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    location?.let { userLocation = LatLng(it.latitude, it.longitude) }
                }
            }
        }

        // Firestore real-time listener
        LaunchedEffect(Unit) {
            db.collection("resources")
                .addSnapshotListener { snapshot, _ ->
                    snapshot?.let {
                        resources = it.documents.map { doc ->
                            ResourceItem(
                                id = doc.id,
                                name = doc.getString("name") ?: "",
                                type = doc.getString("type") ?: "",
                                quantity = (doc.getLong("quantity") ?: 0L).toInt(),
                                latitude = doc.getDouble("latitude"),
                                longitude = doc.getDouble("longitude")
                            )
                        }
                    }
                }
        }

        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Text(
                        AppStrings.get(
                            "Available Resources",
                            language
                        )
                    )
                })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                // Map
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(
                        userLocation ?: LatLng(
                            resources.firstOrNull()?.latitude ?: 0.0,
                            resources.firstOrNull()?.longitude ?: 0.0
                        ),
                        12f
                    )
                }

                GoogleMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(myLocationButtonEnabled = true),
                    properties = MapProperties(isMyLocationEnabled = userLocation != null)
                ) {
                    // Resource markers
                    resources.forEach { resource ->
                        if (resource.latitude != null && resource.longitude != null) {
                            Marker(
                                state = MarkerState(LatLng(resource.latitude, resource.longitude)),
                                title = resource.name,
                                snippet = "${resource.type} - ${resource.quantity}",
                                onClick = {
                                    selectedResource = resource
                                    true
                                }
                            )
                        }
                    }

                    // User location marker
                    userLocation?.let {
                        Marker(
                            state = MarkerState(it),
                            title = AppStrings.get("You are here", language)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Resource list
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(resources) { resource ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(AppStrings.get(resource.name, language))
                                    Text("${AppStrings.get("Type", language)}: ${resource.type}")
                                    Text(
                                        "${
                                            AppStrings.get(
                                                "Quantity",
                                                language
                                            )
                                        }: ${resource.quantity}"
                                    )
                                }
                                Button(onClick = { selectedResource = resource }) {
                                    Text(AppStrings.get("Request", language))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dialog for selected resource
        selectedResource?.let { resource ->
            AlertDialog(
                onDismissRequest = { selectedResource = null },
                title = { Text(AppStrings.get(resource.name, language)) },
                text = {
                    Column {
                        Text("${AppStrings.get("Type", language)}: ${resource.type}")
                        Text("${AppStrings.get("Quantity", language)}: ${resource.quantity}")
                        Text(
                            "${
                                AppStrings.get(
                                    "Location",
                                    language
                                )
                            }: Lat ${resource.latitude ?: "-"}, Lon ${resource.longitude ?: "-"}"
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        // TODO: Implement resource request logic
                        selectedResource = null
                    }) {
                        Text(AppStrings.get("Request", language))
                    }
                },
                dismissButton = {
                    Button(onClick = { selectedResource = null }) {
                        Text(AppStrings.get("Cancel", language))
                    }
                }
            )
        }
    }
}

