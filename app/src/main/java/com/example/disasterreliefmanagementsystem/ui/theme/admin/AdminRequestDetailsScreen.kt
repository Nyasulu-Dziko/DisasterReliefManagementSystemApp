@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.disasterreliefmanagementsystem.viewmodel.admin.RequestDetailsViewModel

@Composable
fun AdminRequestDetailsScreen(
    navController: NavController,
    requestId: String,
    viewModel: RequestDetailsViewModel = hiltViewModel()
) {
    val request by viewModel.request.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Load request on open
    LaunchedEffect(requestId) {
        viewModel.loadRequest(requestId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                error.isNotEmpty() -> Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                request != null -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Title: ${request?.title ?: "N/A"}", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Description: ${request?.description ?: "N/A"}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Location: ${request?.location ?: "Unknown"}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Status: ${request?.status ?: "Pending"}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Reported By: ${request?.reportedBy ?: "Unknown"}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Date: ${request?.date ?: "Unknown"}")
                    }
                }
            }
        }
    }
}
