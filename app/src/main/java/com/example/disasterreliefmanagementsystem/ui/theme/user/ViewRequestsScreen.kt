@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.Manifest
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.utils.*
import com.example.disasterreliefmanagementsystem.viewmodel.user.ViewRequestsViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

@Composable
fun ViewRequestsScreen(
    navController: NavController,
    viewModel: ViewRequestsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as Activity
    val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    var currentLocation by remember { mutableStateOf("") }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var showGpsDialog by remember { mutableStateOf(false) }

    val requests by viewModel.requests.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        if (isLocationPermissionGranted(activity)) {
            fetchNearbyRequests(activity, fusedLocationClient, viewModel) { lat, lng ->
                currentLocation = if (lat != null && lng != null) "$lat, $lng" else ""
            }
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    if (isLocationPermissionPermanentlyDenied(activity))
                        "Location permission permanently denied. Enable from settings."
                    else
                        "Location permission denied."
                )
            }
        }
    }

    // Auto-fetch location & nearby requests
    LaunchedEffect(Unit) {
        when {
            !isLocationPermissionGranted(activity) -> showPermissionDialog = true
            !isGpsEnabled(activity) -> showGpsDialog = true
            else -> fetchNearbyRequests(activity, fusedLocationClient, viewModel) { lat, lng ->
                currentLocation = if (lat != null && lng != null) "$lat, $lng" else ""
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("View Requests") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = currentLocation,
                onValueChange = { currentLocation = it },
                label = { Text("Your Location") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    when {
                        !isLocationPermissionGranted(activity) -> showPermissionDialog = true
                        !isGpsEnabled(activity) -> showGpsDialog = true
                        else -> fetchNearbyRequests(
                            activity,
                            fusedLocationClient,
                            viewModel
                        ) { lat, lng ->
                            currentLocation = if (lat != null && lng != null) "$lat, $lng" else ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Use Current Location") }

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
            }

            if (error.isNotBlank()) {
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(requests) { request ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Need: ${request.need}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Location: ${request.location}")
                            Text("Requested by: ${request.userName}")
                        }
                    }
                }
            }

        }
    }

    if (showPermissionDialog) {
        LocationPermissionDialog(
            onDismiss = { showPermissionDialog = false },
            onGrant = { permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            ) }
        )
    }

    if (showGpsDialog) {
        GpsOffDialog(
            onDismiss = { showGpsDialog = false },
            onOpenSettings = {
                openAppSettings(context)
                showGpsDialog = false
            }
        )
    }
}

// -------------------- Helper --------------------
private fun fetchNearbyRequests(
    activity: Activity,
    fusedLocationClient: FusedLocationProviderClient,
    viewModel: ViewRequestsViewModel,
    onLocationFetched: (Double?, Double?) -> Unit
) {
    getCurrentLocation(activity, fusedLocationClient) { lat, lng ->
        onLocationFetched(lat, lng)
        if (lat != null && lng != null) {
            viewModel.loadNearbyRequests(lat, lng)
        }
    }
}
