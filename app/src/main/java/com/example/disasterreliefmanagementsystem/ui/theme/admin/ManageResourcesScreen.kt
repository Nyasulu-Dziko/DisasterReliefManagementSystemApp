package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.model.Resource
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.example.disasterreliefmanagementsystem.viewmodel.offline.ResourceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageResourcesScreen(
    navController: NavController,
    resourceViewModel: ResourceViewModel
) {
    val resources by resourceViewModel.resources.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Manage Resources") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                // ✅ Navigate to Add Resource (no ID)
                navController.navigate(AdminRoutes.ADD_EDIT_RESOURCE)
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Resource")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(resources) { resource ->
                ResourceItem(
                    resource = resource,
                    onEdit = {
                        // ✅ Navigate to Edit Resource (with ID)
                        navController.navigate("${AdminRoutes.ADD_EDIT_RESOURCE}/${resource.id}")
                    },
                    onDelete = {
                        resourceViewModel.deleteResource(resource.id.toString())
                    }
                )
            }
        }
    }
}

@Composable
fun ResourceItem(
    resource: Resource,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = resource.name ?: "Unnamed Resource", style = MaterialTheme.typography.titleMedium)
            Text(text = "Type: ${resource.type}")
            Text(text = "Quantity: ${resource.quantity}")
            Text(text = "Location: ${resource.location}")

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}
