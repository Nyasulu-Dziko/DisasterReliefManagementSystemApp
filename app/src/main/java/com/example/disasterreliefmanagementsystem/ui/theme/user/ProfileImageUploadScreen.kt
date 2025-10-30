@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.disasterreliefmanagementsystem.ui.theme.user

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage

@Composable
fun ProfileImageUploadScreen() {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Show selected image preview
        selectedImageUri?.let { uri ->
            Image(
                painter = rememberAsyncImagePainter(uri),
                contentDescription = "Selected Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }

        // Image picker button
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
                            // Update Firebase Auth profile photo
                            currentUser?.updateProfile(
                                userProfileChangeRequest { photoUri = Uri.parse(downloadUrl) }
                            )?.addOnCompleteListener { task ->
                                isUploading = false
                                if (task.isSuccessful) {
                                    statusMsg = "Profile updated successfully!"
                                    // Update Firestore user document
                                    updateFirestoreUserProfile(downloadUrl)
                                } else {
                                    statusMsg = task.exception?.message ?: "Failed to update profile"
                                }
                            }
                        },
                        onFailure = { e ->
                            isUploading = false
                            statusMsg = e.message ?: "Upload failed"
                        }
                    )
                }
            },
            enabled = selectedImageUri != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Upload Image")
        }

        if (isUploading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (statusMsg.isNotEmpty()) {
            Text(statusMsg)
        }
    }
}

@Composable
fun ImagePicker(onImagePicked: (uri: Uri) -> Unit) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onImagePicked(it) }
    }

    Button(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
        Text("Select Image")
    }
}

fun uploadImageToFirebaseStorage(
    uri: Uri,
    folder: String = "profile_images",
    onSuccess: (downloadUrl: String) -> Unit,
    onFailure: (Exception) -> Unit
) {
    val storageRef = Firebase.storage.reference
    val imageRef = storageRef.child("$folder/${System.currentTimeMillis()}.jpg")

    imageRef.putFile(uri)
        .addOnSuccessListener {
            imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                onSuccess(downloadUrl.toString())
            }
        }
        .addOnFailureListener { e ->
            onFailure(e)
        }
}

fun updateFirestoreUserProfile(photoUrl: String) {
    val user = FirebaseAuth.getInstance().currentUser ?: return
    val db = Firebase.firestore
    val userRef = db.collection("users").document(user.uid)

    userRef.update("profilePhotoUrl", photoUrl)
        .addOnSuccessListener {
            // Firestore updated successfully
        }
        .addOnFailureListener {
            // Optional: handle Firestore update failure
        }
}
