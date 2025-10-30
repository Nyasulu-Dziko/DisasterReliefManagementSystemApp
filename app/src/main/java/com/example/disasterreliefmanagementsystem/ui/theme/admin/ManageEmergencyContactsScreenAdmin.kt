@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.model.EmergencyContact
import com.example.disasterreliefmanagementsystem.navigation.navigateToAddEditContact
import com.example.disasterreliefmanagementsystem.viewmodel.admin.ManageEmergencyContactsViewModel

@Composable
fun ManageEmergencyContactsScreenAdmin(
    navController: NavController,
    viewModel: ManageEmergencyContactsViewModel = hiltViewModel()
) {
    val contacts by viewModel.contacts.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var contactToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Emergency Contacts") },
                actions = {
                    IconButton(onClick = {
                        navController.navigateToAddEditContact() // Add new contact
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Contact")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                error.isNotEmpty() -> {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                contacts.isEmpty() -> {
                    Text(
                        text = "No contacts found.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(contacts) { contact ->
                            ContactItem(
                                contact = contact,
                                onEdit = { navController.navigateToAddEditContact(contact.id) },
                                onDelete = {
                                    contact.id?.let { contactToDelete = it }
                                }
                            )
                        }
                    }
                }
            }

            // Confirm deletion dialog
            contactToDelete?.let { id ->
                AlertDialog(
                    onDismissRequest = { contactToDelete = null },
                    title = { Text("Delete Contact") },
                    text = { Text("Are you sure you want to delete this contact?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteContact(id) { contactToDelete = null }
                        }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { contactToDelete = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ContactItem(
    contact: EmergencyContact,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = contact.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "📍 ${contact.location}")
            Text(text = "📞 ${contact.phone}")

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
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
