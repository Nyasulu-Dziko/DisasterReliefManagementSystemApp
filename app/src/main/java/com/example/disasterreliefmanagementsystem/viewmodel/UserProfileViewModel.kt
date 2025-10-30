package com.example.disasterreliefmanagementsystem.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserProfileViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _photoUrl = MutableStateFlow<String?>(null)
    val photoUrl: StateFlow<String?> = _photoUrl

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val user = auth.currentUser
        user?.let {
            _email.value = it.email ?: ""
            firestore.collection("users").document(it.uid).get()
                .addOnSuccessListener { doc ->
                    _displayName.value = doc.getString("displayName") ?: ""
                    _photoUrl.value = doc.getString("photoUrl")
                }
        }
    }

    fun updateDisplayName(newName: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _isLoading.value = true
                firestore.collection("users").document(uid)
                    .update("displayName", newName)
                    .await()
                _displayName.value = newName
                _message.value = "Display name updated successfully"
            } catch (e: Exception) {
                _message.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateEmail(newEmail: String) {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                _isLoading.value = true
                user.updateEmail(newEmail).await()
                firestore.collection("users").document(user.uid)
                    .update("email", newEmail).await()
                _email.value = newEmail
                _message.value = "Email updated successfully"
            } catch (e: Exception) {
                _message.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updatePassword(newPassword: String) {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                _isLoading.value = true
                user.updatePassword(newPassword).await()
                _message.value = "Password updated successfully"
            } catch (e: Exception) {
                _message.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadProfilePhoto(uri: Uri) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val ref = storage.reference.child("profile_photos/$uid.jpg")
                ref.putFile(uri).await()
                val url = ref.downloadUrl.await().toString()
                firestore.collection("users").document(uid)
                    .update("photoUrl", url).await()
                _photoUrl.value = url
                _message.value = "Profile photo updated"
            } catch (e: Exception) {
                _message.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun deleteAccount(onResult: (Boolean, String?) -> Unit) {
        val user = auth.currentUser ?: return
        val uid = user.uid
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Delete profile photo from Storage
                firestore.collection("users").document(uid).get()
                    .addOnSuccessListener { doc ->
                        val photoUrl = doc.getString("photoUrl")
                        photoUrl?.let {
                            storage.getReferenceFromUrl(it).delete()
                        }
                    }

                // Delete Firestore user document
                firestore.collection("users").document(uid).delete().await()

                // Delete Auth user
                user.delete().await()

                _message.value = "Account deleted successfully"
                onResult(true, null)
            } catch (e: Exception) {
                _message.value = e.localizedMessage
                onResult(false, e.localizedMessage)
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun reauthenticateUser(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val user = auth.currentUser ?: return
        val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

}
