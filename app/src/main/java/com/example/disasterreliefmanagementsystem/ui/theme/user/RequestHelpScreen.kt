@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.disasterreliefmanagementsystem.utils.*
import com.example.disasterreliefmanagementsystem.viewmodel.SettingsViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.user.RequestHelpViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RequestHelpScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel,
    viewModel: RequestHelpViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val coroutineScope = rememberCoroutineScope()
    val fusedLocationClient: FusedLocationProviderClient =
        remember { LocationServices.getFusedLocationProviderClient(context) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var reportedBy by remember { mutableStateOf("") }
    val date = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }
    var need by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var showGpsDialog by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val categories = listOf("Food", "Water", "Medical", "Shelter", "Others")
    val language by settingsViewModel.selectedLanguage.collectAsState()
    val location by viewModel.locationAddress.collectAsState()
    val photoUri by viewModel.photoUri.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted && activity != null) {
            viewModel.fetchLocation(context, activity, fusedLocationClient)
        } else {
            coroutineScope.launch {
                val msg = if (activity != null && isLocationPermissionPermanentlyDenied(activity))
                    AppStrings.get("Location permission permanently denied", language)
                else AppStrings.get("Location permission denied", language)
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            val savedUri = saveBitmapToUri(context, it)
            viewModel.setPhoto(savedUri)
        }
    }

    LaunchedEffect(Unit) {
        if (activity != null) {
            when {
                !isLocationPermissionGranted(activity) -> showPermissionDialog = true
                !isGpsEnabled(context) -> showGpsDialog = true
                else -> viewModel.fetchLocation(context, activity, fusedLocationClient)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(AppStrings.get("Request Help", language)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

                OutlinedTextField(title, { title = it }, label = { Text(AppStrings.get("Title", language)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text(AppStrings.get("Description", language)) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                OutlinedTextField(reportedBy, { reportedBy = it }, label = { Text(AppStrings.get("Reported By", language)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(date, {}, label = { Text(AppStrings.get("Date", language)) }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                OutlinedTextField(need, { need = it }, label = { Text(AppStrings.get("What you need", language)) }, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(AppStrings.get("Category", language)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(categoryExpanded) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(AppStrings.get(cat, language)) }, onClick = { category = cat; categoryExpanded = false })
                        }
                    }
                }

                OutlinedTextField(location, {}, label = { Text(AppStrings.get("Location", language)) }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                OutlinedButton(onClick = { activity?.let { viewModel.fetchLocation(context, it, fusedLocationClient) } }, modifier = Modifier.fillMaxWidth()) { Text(AppStrings.get("Use Current Location", language)) }
                Button(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.fillMaxWidth()) { Text(AppStrings.get("Attach Photo", language)) }
                photoUri?.let { uri ->
                    Image(painter = rememberAsyncImagePainter(uri), contentDescription = null, modifier = Modifier.fillMaxWidth().height(200.dp))
                }

                Button(
                    onClick = {
                        if (title.isBlank() || description.isBlank() || reportedBy.isBlank() || need.isBlank() || location.isBlank()) {
                            coroutineScope.launch { snackbarHostState.showSnackbar(AppStrings.get("Please fill all required fields", language)) }
                            return@Button
                        }

                        viewModel.requestHelpWithDetails(
                            title = title,
                            description = description,
                            reportedBy = reportedBy,
                            date = date,
                            need = need,
                            category = category,
                            photoUri = photoUri
                        ) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(AppStrings.get("Request submitted!", language))
                                navController.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) AppStrings.get("Submitting...", language) else AppStrings.get("Submit", language))
                }
            }

            if (isLoading) CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

            if (showGpsDialog) {
                GpsOffDialog(
                    onDismiss = { showGpsDialog = false },
                    onOpenSettings = {
                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                        showGpsDialog = false
                    }
                )
            }

            if (showPermissionDialog) {
                LocationPermissionDialog(
                    onDismiss = { showPermissionDialog = false },
                    onGrant = {
                        permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                        showPermissionDialog = false
                    }
                )
            }
        }
    }
}
