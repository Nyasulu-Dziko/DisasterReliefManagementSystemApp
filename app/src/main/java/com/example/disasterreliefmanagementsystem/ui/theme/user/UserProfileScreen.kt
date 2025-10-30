@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.disasterreliefmanagementsystem.utils.AppStrings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage

@Composable
fun UserProfileScreen(
    navController: NavHostController,
    language: String) {
    val user = FirebaseAuth.getInstance().currentUser
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf("") }
    val currentPhotoUrl = user?.photoUrl

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = AppStrings.get("Profile Screen", language),
            style = MaterialTheme.typography.titleLarge
        )

        // Display current profile picture or selected image
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val displayUri = selectedImageUri ?: currentPhotoUrl
            displayUri?.let { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Profile Image",
                    modifier = Modifier
                        .size(150.dp)
                )
            }
        }

        // Pick a new image
        ImagePicker { uri ->
            selectedImageUri = uri
            statusMsg = ""
        }

        // Upload button
        Button(
            onClick = {
                selectedImageUri?.let { uri ->
                    isUploading = true
                    uploadImageToFirebaseStorage(
                        uri = uri,
                        onSuccess = { downloadUrl ->
                            FirebaseAuth.getInstance().currentUser?.updateProfile(
                                userProfileChangeRequest { photoUri = Uri.parse(downloadUrl) }
                            )
                            statusMsg = "Profile updated successfully!"
                            selectedImageUri = null
                            isUploading = false
                        },
                        onFailure = { exception ->
                            statusMsg = "Upload failed: ${exception.message}"
                            isUploading = false
                        }
                    )
                }
            },
            enabled = selectedImageUri != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Upload Image")
        }

        if (isUploading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (statusMsg.isNotEmpty()) Text(statusMsg, textAlign = TextAlign.Center)
    }
}

// Helper function to upload image to Firebase Storage
fun uploadImageToFirebaseStorage(
    uri: Uri,
    onSuccess: (downloadUrl: String) -> Unit,
    onFailure: (Exception) -> Unit
) {
    val storageRef = FirebaseStorage.getInstance().reference
        .child("profile_images/${FirebaseAuth.getInstance().currentUser?.uid}.jpg")

    storageRef.putFile(uri)
        .addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                onSuccess(downloadUrl.toString())
            }.addOnFailureListener { exception ->
                onFailure(exception)
            }
        }
        .addOnFailureListener { exception ->
            onFailure(exception)
        }
}
