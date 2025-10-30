@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.Manifest
import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.disasterreliefmanagementsystem.utils.*
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.user.ReportIncidentViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import java.util.*

@Composable
fun ReportIncidentScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    viewModel: ReportIncidentViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val language by settingsViewModel.selectedLanguage.collectAsState()

    // Form state
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var reportedBy by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var showGpsDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // ---------------- Permissions ----------------
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            safeFetchLocation(context, fusedLocationClient) { latLng ->
                location = latLng.toAddress(context)
            }
        } else {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    if (activity != null && isLocationPermissionPermanentlyDenied(activity))
                        AppStrings.get("Location permission permanently denied", language)
                    else AppStrings.get("Location permission denied", language)
                )
            }
        }
    }

    // ---------------- Camera ----------------
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            photoUri = saveBitmapToUri(context, it)
        }
    }

    // ---------------- Auto-fetch Location ----------------
    LaunchedEffect(Unit) {
        if (activity != null) {
            when {
                !isLocationPermissionGranted(activity) -> showPermissionDialog = true
                !isGpsEnabled(context) -> showGpsDialog = true
                else -> safeFetchLocation(context, fusedLocationClient) { latLng ->
                    location = latLng.toAddress(context)
                }
            }
        }
    }

    // ---------------- UI ----------------
    Scaffold(
        topBar = { TopAppBar(title = { Text(AppStrings.get("Report Incident", language)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Text fields
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(AppStrings.get("Title", language)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(AppStrings.get("Description", language)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = reportedBy,
                onValueChange = { reportedBy = it },
                label = { Text(AppStrings.get("Reported By", language)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(AppStrings.get("Location", language)) },
                modifier = Modifier.fillMaxWidth()
            )

            // Use current location button
            OutlinedButton(
                onClick = {
                    when {
                        activity != null && !isLocationPermissionGranted(activity) -> showPermissionDialog = true
                        !isGpsEnabled(context) -> showGpsDialog = true
                        else -> safeFetchLocation(context, fusedLocationClient) { latLng ->
                            location = latLng.toAddress(context)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.get("Use Current Location", language))
            }

            // Capture photo button
            Button(
                onClick = { cameraLauncher.launch(null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.get("Capture Photo", language))
            }

            photoUri?.let { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            // Submit incident
            Button(
                onClick = {
                    viewModel.submitIncident(
                        title = title,
                        description = description,
                        reportedBy = reportedBy,
                        location = location,
                        photoUri = photoUri
                    )
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(AppStrings.get("Incident submitted", language))
                    }
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.get("Submit", language))
            }
        }
    }

    // ---------------- Dialogs ----------------
    if (showPermissionDialog) {
        LocationPermissionDialog(
            onDismiss = { showPermissionDialog = false },
            onGrant = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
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

// ---------------- Helpers ----------------
private fun safeFetchLocation(
    context: Context,
    fusedLocationClient: FusedLocationProviderClient,
    onResult: (Pair<Double?, Double?>) -> Unit
) {
    try {
        getCurrentLocation(context as? Activity ?: return, fusedLocationClient) { lat, lng ->
            onResult(lat to lng)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun Pair<Double?, Double?>.toAddress(context: Context): String {
    val geoCoder = android.location.Geocoder(context, Locale.getDefault())
    return try {
        val addresses = geoCoder.getFromLocation(first ?: 0.0, second ?: 0.0, 1)
        if (!addresses.isNullOrEmpty()) addresses[0].getAddressLine(0) ?: "" else ""
    } catch (e: Exception) {
        ""
    }
}
