package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.disasterreliefmanagementsystem.model.User

@Composable
fun EditVolunteerBottomSheet(
    volunteer: User,
    onSave: (User) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember { mutableStateOf(volunteer.displayName ?: "") }
    var email by remember { mutableStateOf(volunteer.email ?: "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Edit Volunteer", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Display Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { onSave(volunteer.copy(displayName = name, email = email)) }) {
                Text("Save")
            }
        }
    }
}
