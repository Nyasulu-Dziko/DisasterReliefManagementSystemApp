@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.model.Incident
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.example.disasterreliefmanagementsystem.viewmodel.admin.ManageIncidentsViewModel

@Composable
fun ManageIncidentsScreen(
    navController: NavController,
    viewModel: ManageIncidentsViewModel = hiltViewModel()
) {
    val incidents by viewModel.incidents.collectAsState(initial = emptyList())
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Reported Incidents") }) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {

            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(incidents) { incident ->
                    IncidentCard(incident = incident) {
                        // Navigate to Incident Details
                        navController.navigate(AdminRoutes.MANAGE_INCIDENTS)
                    }
                }
            }
        }
    }
}

@Composable
fun IncidentCard(
    incident: Incident,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = incident.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = incident.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Reported by: ${incident.reportedBy}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
