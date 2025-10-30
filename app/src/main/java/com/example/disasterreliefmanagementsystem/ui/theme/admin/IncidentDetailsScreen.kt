package com.example.disasterreliefmanagementsystem.ui.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.disasterreliefmanagementsystem.viewmodel.admin.IncidentDetailsViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncidentDetailsScreen(
    navController: NavController,
    incidentId: String,
    viewModel: IncidentDetailsViewModel = hiltViewModel()
) {
    val incident by viewModel.incident.collectAsState()
    val error by viewModel.error.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(incidentId) {
        viewModel.loadIncidentById(incidentId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Incident Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (incident == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("Reporter: ${incident!!.reporterName}", fontWeight = FontWeight.Bold)
                Text("Location: ${incident!!.location}")
                Text("Status: ${incident!!.status}")
                Spacer(Modifier.height(8.dp))
                Text(incident!!.description)

                Spacer(Modifier.height(8.dp))

                incident!!.imageUrl?.let {
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                incident!!.latitude?.let { lat ->
                    incident!!.longitude?.let { lng ->
                        val location = LatLng(lat, lng)
                        val cameraPositionState = rememberCameraPositionState {
                            position = CameraPosition.fromLatLngZoom(location, 14f)
                        }
                        GoogleMap(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            cameraPositionState = cameraPositionState
                        ) {
                            Marker(state = MarkerState(position = location), title = incident!!.location)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(onClick = {
                        viewModel.updateStatus(incident!!.id, "Resolved")
                    }) {
                        Text("Mark Resolved")
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                viewModel.deleteIncident(incident!!.id) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
