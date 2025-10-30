package com.example.disasterreliefmanagementsystem.viewmodel

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

enum class UserRole { ADMIN, USER, UNKNOWN }

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    private val EMAIL_KEY = stringPreferencesKey("saved_email")

    val savedEmail: StateFlow<String?> = dataStore.data
        .map { prefs -> prefs[EMAIL_KEY] }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _userRole = MutableStateFlow(UserRole.UNKNOWN)
    val userRole: StateFlow<UserRole> = _userRole

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    init {
        // Listen for auth state changes
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
            firebaseAuth.currentUser?.uid?.let { fetchUserRole(it) }
        }
    }
    /** Save last used email in DataStore */
    fun saveEmail(email: String) {
        viewModelScope.launch {
            dataStore.edit { prefs -> prefs[EMAIL_KEY] = email }
        }
    }
    fun clearSavedEmail() {
        viewModelScope.launch {
            dataStore.edit { prefs -> prefs.remove(EMAIL_KEY) }
        }
    }
    /** Login user and fetch role from Firestore */
    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val result = auth.signInWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("Missing UID after login")

                // 1️⃣ Fetch user role
                fetchUserRole(uid)

                // 2️⃣ Save email
                saveEmail(email)

                // 3️⃣ Update current user
                _currentUser.value = auth.currentUser

                // 4️⃣ Subscribe to "allUsers" topic
                subscribeUserToAllUsersTopic()

                onResult(true, null)
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                _userRole.value = UserRole.UNKNOWN
                _currentUser.value = null
                onResult(false, e.localizedMessage)
            } finally {
                _isLoading.value = false
            }
        }
    }
    /** Register user with role */
    fun register(
        email: String,
        password: String,
        displayName: String,
        isAdmin: Boolean = false,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("Missing UID after registration")

                val role = if (isAdmin) "ADMIN" else "USER"
                val userMap = mapOf(
                    "email" to email,
                    "displayName" to displayName,
                    "role" to role
                )

                firestore.collection("users").document(uid).set(userMap).await()

                // Update current user and role
                _currentUser.value = auth.currentUser
                _userRole.value = if (isAdmin) UserRole.ADMIN else UserRole.USER

                // ✅ Subscribe new user to "allUsers" topic
                subscribeUserToAllUsersTopic()

                onResult(true, null)
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                _userRole.value = UserRole.UNKNOWN
                onResult(false, e.localizedMessage)
            } finally {
                _isLoading.value = false
            }
        }
    }
    /** Subscribe user to "allUsers" FCM topic */
    fun subscribeUserToAllUsersTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic("allUsers")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("FCM", "Subscribed to allUsers topic")
                } else {
                    Log.e("FCM", "Failed to subscribe to topic", task.exception)
                }
            }
    }
    /** Fetch user role from Firestore */
    fun fetchUserRole(uid: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val doc = firestore.collection("users").document(uid).get().await()
                val role = doc.getString("role") ?: "UNKNOWN"

                _userRole.value = when (role.uppercase()) {
                    "ADMIN" -> UserRole.ADMIN
                    "USER" -> UserRole.USER
                    else -> UserRole.UNKNOWN
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                _userRole.value = UserRole.UNKNOWN
            } finally {
                _isLoading.value = false
            }
        }
    }
    /** Upload profile photo */
    fun uploadProfilePhoto(uri: Uri, context: android.content.Context) {
        val user = auth.currentUser ?: return
        val storageRef = FirebaseStorage.getInstance().reference.child("profile_photos/${user.uid}.jpg")

        storageRef.putFile(uri)
            .addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    val profileUpdates = userProfileChangeRequest { photoUri = downloadUri }
                    user.updateProfile(profileUpdates).addOnCompleteListener {
                        Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
                        _currentUser.value = auth.currentUser
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Upload failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /** Update email */
    fun updateEmail(newEmail: String, context: android.content.Context) {
        auth.currentUser?.updateEmail(newEmail)?.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Email updated", Toast.LENGTH_SHORT).show()
                _currentUser.value = auth.currentUser
            } else {
                Toast.makeText(context, "Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Update password */
    fun updatePassword(newPassword: String, context: android.content.Context) {
        auth.currentUser?.updatePassword(newPassword)?.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Password updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    /** Clear error manually */
    fun clearError() {
        _errorMessage.value = null
    }
    fun deleteAccount(onResult: (Boolean) -> Unit) {
        val user = auth.currentUser
        user?.delete()?.addOnCompleteListener { task ->
            onResult(task.isSuccessful)
        } ?: onResult(false)
    }
    fun reauthenticateAndDelete(password: String, onResult: (Boolean) -> Unit) {
        val user = auth.currentUser
        if (user == null || user.email.isNullOrEmpty()) {
            onResult(false)
            return
        }

        val credential = EmailAuthProvider.getCredential(user.email!!, password)
        user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
            if (reauthTask.isSuccessful) {
                user.delete().addOnCompleteListener { deleteTask ->
                    onResult(deleteTask.isSuccessful)
                }
            } else {
                onResult(false)
            }
        }
    }
    // Inside AuthViewModel.kt

    private val REMEMBER_ME_KEY = stringPreferencesKey("remember_me")

    val rememberMe: StateFlow<Boolean> = dataStore.data
        .map { prefs -> prefs[REMEMBER_ME_KEY] == "true" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setRememberMe(remember: Boolean) {
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[REMEMBER_ME_KEY] = remember.toString()
            }
        }
    }
    fun clearRememberMe() {
        viewModelScope.launch {
            dataStore.edit { prefs -> prefs.remove(REMEMBER_ME_KEY) }
        }
    }
    /** Logout */
    fun logout() {
        viewModelScope.launch {
            FirebaseAuth.getInstance().signOut()
            _currentUser.value = null
            _userRole.value = UserRole.UNKNOWN
        }
    }

    fun getAdminTopBarTitle(route: String?): String {
        return when {
            route?.startsWith("admin_dashboard") == true -> "Admin Dashboard"
            route?.startsWith(AdminRoutes.MANAGE_RESOURCES) == true -> "Manage Resources"
            route?.startsWith("manage_emergency_contacts") == true -> "Emergency Contacts"
            route?.startsWith("view_requests") == true -> "Manage Requests"
            route?.startsWith("manage_incidents") == true -> "Reported Incidents"  // ✅ corrected
            route?.startsWith("admin_settings") == true -> "Admin Settings"
            else -> ""
        }
    }

}
