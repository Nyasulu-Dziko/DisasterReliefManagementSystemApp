package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.AppUser
import com.example.disasterreliefmanagementsystem.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ManageUsersViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _users = MutableStateFlow<List<AppUser>>(emptyList())
    val users: StateFlow<List<AppUser>> = _users

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    /**
     * Load all users (admin only)
     */
    fun loadUsers() {
        viewModelScope.launch {
            try {
                val snapshot = firestore.collection("users").get().await()

                val userList = snapshot.documents.map { doc ->
                    val roleString = doc.getString("role") ?: "USER"
                    val role = when (roleString) {
                        "ADMIN" -> UserRole.ADMIN
                        else -> UserRole.USER
                    }

                    AppUser(
                        uid = doc.id,
                        email = doc.getString("email") ?: "",
                        displayName = doc.getString("displayName") ?: "",
                        role = role
                    )
                }

                _users.value = userList
                _error.value = null

            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    _error.value = "Access denied. Only admins can manage users."
                } else {
                    _error.value = e.localizedMessage
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    /**
     * Update a user's role (admin only)
     */
    fun updateUserRole(userId: String, newRole: String) {
        viewModelScope.launch {
            try {
                firestore.collection("users").document(userId)
                    .update("role", newRole)
                    .await()

                // Update local list immediately for UI feedback
                _users.value = _users.value.map {
                    if (it.uid == userId) it.copy(role = if (newRole == "ADMIN") UserRole.ADMIN else UserRole.USER)
                    else it
                }

            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    _error.value = "You don't have permission to update roles."
                } else {
                    _error.value = e.localizedMessage
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }
}
