package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.model.User
import com.example.disasterreliefmanagementsystem.viewmodel.admin.ManageVolunteersViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageVolunteersScreen(
    navController: NavController,
    viewModel: ManageVolunteersViewModel = hiltViewModel()
) {
    val volunteers by viewModel.volunteers.collectAsState()
    val error by viewModel.error.collectAsState()
    val scope = rememberCoroutineScope()
    var showAddSheet by remember { mutableStateOf(false) }
    var editVolunteer by remember { mutableStateOf<User?>(null) }

    // Create a SnackbarHostState
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Manage Volunteers") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) { Text("+") }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) } // attach host
    ) { padding ->

        LazyColumn(modifier = Modifier.padding(padding)) {
            items(volunteers) { volunteer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clickable { editVolunteer = volunteer },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(volunteer.displayName ?: "")
                        Text(volunteer.email ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { scope.launch { viewModel.deleteVolunteer(volunteer.id) {} } }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
                Divider()
            }
        }

        if (showAddSheet) {
            ModalBottomSheet(onDismissRequest = { showAddSheet = false }) {
                AddVolunteerBottomSheet(
                    onSave = { user ->
                        viewModel.addVolunteer(user) { success, tempPassword ->
                            if (success) {
                                showAddSheet = false
                                // Show temp password to admin for sharing
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Volunteer created. Temp password: $tempPassword"
                                    )
                                }
                            }
                        }
                    },
                    onCancel = { showAddSheet = false }
                )
            }
        }

        editVolunteer?.let { volunteer ->
            ModalBottomSheet(onDismissRequest = { editVolunteer = null }) {
                EditVolunteerBottomSheet(
                    volunteer = volunteer,
                    onSave = { updated -> viewModel.updateVolunteer(updated) { editVolunteer = null } },
                    onCancel = { editVolunteer = null }
                )
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }
    }
}
