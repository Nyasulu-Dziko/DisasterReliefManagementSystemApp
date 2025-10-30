package com.example.disasterreliefmanagementsystem.ui.theme.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.model.Resource
import com.example.disasterreliefmanagementsystem.viewmodel.offline.ResourceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditResourceScreen(
    navController: NavController,
    resourceViewModel: ResourceViewModel,
    resourceId: String?
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    LaunchedEffect(resourceId) {
        if (!resourceId.isNullOrEmpty()) {
            resourceViewModel.getResourceById(resourceId) { resource ->
                resource?.let {
                    name = it.name.toString()
                    type = it.type
                    quantity = it.quantity.toString()
                    location = it.location.toString()
                }
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (resourceId == null) "Add Resource" else "Edit Resource") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Resource Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    val res = Resource(
                        id = resourceId ?: "",
                        name = name,
                        type = type,
                        quantity = quantity.toIntOrNull() ?: 0,
                        location = location
                    )
                    resourceViewModel.addOrUpdateResource(res)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (resourceId == null) "Add Resource" else "Update Resource")
            }
        }
    }
}
