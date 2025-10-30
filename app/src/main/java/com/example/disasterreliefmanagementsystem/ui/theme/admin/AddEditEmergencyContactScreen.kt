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
import com.example.disasterreliefmanagementsystem.data.local.entity.EmergencyContactEntity
import com.example.disasterreliefmanagementsystem.viewmodel.offline.EmergencyContactViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEmergencyContactScreen(
    navController: NavController,
    contactId: String?,
    viewModel: EmergencyContactViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val db = FirebaseFirestore.getInstance()

    // Form state
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Load existing contact from Firestore (if editing)
    LaunchedEffect(contactId) {
        if (!contactId.isNullOrEmpty()) {
            try {
                isLoading = true
                val doc = db.collection("emergency_contacts")
                    .document(contactId)
                    .get()
                    .await()
                if (doc.exists()) {
                    name = doc.getString("name") ?: ""
                    phone = doc.getString("phone") ?: ""
                    location = doc.getString("location") ?: ""
                    organization = doc.getString("organization") ?: ""
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load contact details: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (contactId == null) "Add Emergency Contact" else "Edit Emergency Contact") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = organization,
                onValueChange = { organization = it },
                label = { Text("Organization") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location / Address") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    scope.launch {
                        errorMessage = null
                        successMessage = null

                        if (name.isBlank() || phone.isBlank() || location.isBlank()) {
                            errorMessage = "Please fill all required fields."
                            return@launch
                        }

                        isLoading = true
                        try {
                            // Create or update entity
                            val newContact = EmergencyContactEntity(
                                id = contactId ?: java.util.UUID.randomUUID().toString(),
                                name = name,
                                phone = phone,
                                location = location,
                                organization = organization,
                                synced = false
                            )

                            // Save to Room
                            viewModel.addOrUpdateContact(newContact)

                            // Optional: sync to Firestore
                            val contactData = mapOf(
                                "name" to name,
                                "phone" to phone,
                                "location" to location,
                                "organization" to organization
                            )

                            if (contactId.isNullOrEmpty()) {
                                db.collection("emergency_contacts").add(contactData).await()
                                successMessage = "Contact added successfully."
                            } else {
                                db.collection("emergency_contacts").document(contactId)
                                    .set(contactData)
                                    .await()
                                successMessage = "Contact updated successfully."
                            }

                            navController.popBackStack()
                        } catch (e: Exception) {
                            errorMessage = "Failed to save contact: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(if (contactId == null) "Add Contact" else "Update Contact")
            }

            if (isLoading)
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            successMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}
