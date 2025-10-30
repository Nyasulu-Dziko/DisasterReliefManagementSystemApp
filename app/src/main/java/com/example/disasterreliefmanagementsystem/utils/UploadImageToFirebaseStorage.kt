package com.example.disasterreliefmanagementsystem.utils

import android.net.Uri
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage

/**
 * Uploads an image to Firebase Storage and returns the download URL via callback.
 *
 * @param uri The local URI of the image to upload.
 * @param folderName The folder in Firebase Storage where the image will be saved.
 * @param onSuccess Callback with the download URL string if upload succeeds.
 * @param onFailure Callback with exception if upload fails.
 */
fun uploadImageToFirebaseStorage(
    uri: Uri,
    folderName: String = "profile_images",
    onSuccess: (downloadUrl: String) -> Unit,
    onFailure: (exception: Exception) -> Unit
) {
    try {
        val storage: FirebaseStorage = Firebase.storage
        val fileName = "${System.currentTimeMillis()}.jpg"
        val storageRef = storage.reference.child("$folderName/$fileName")

        val uploadTask = storageRef.putFile(uri)
        uploadTask.addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                onSuccess(downloadUri.toString())
            }.addOnFailureListener { exception ->
                onFailure(exception)
            }
        }.addOnFailureListener { exception ->
            onFailure(exception)
        }
    } catch (e: Exception) {
        onFailure(e)
    }
}
