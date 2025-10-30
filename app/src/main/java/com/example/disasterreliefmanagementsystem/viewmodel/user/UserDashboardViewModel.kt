package com.example.disasterreliefmanagementsystem.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserDashboardState(
    val totalIncidents: Int = 0,
    val totalResources: Int = 0,
    val totalRequests: Int = 0,
    val totalEmergencyContacts: Int = 0,
    val loading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class UserDashboardViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> get() = _userName

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> get() = _error

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    private val _uiState = MutableStateFlow(UserDashboardState())
    val uiState: StateFlow<UserDashboardState> get() = _uiState

    init {
        fetchUserInfo()
        fetchDashboardStats()
    }

    private fun fetchUserInfo() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val uid = currentUser.uid
            firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    _userName.value = doc.getString("name") ?: "User"
                }
                .addOnFailureListener { e ->
                    _error.value = "Failed to fetch user info: ${e.message}"
                }
        } else {
            _error.value = "No logged-in user found."
        }
    }

    private fun fetchDashboardStats() {
        val currentUser = auth.currentUser ?: return
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Total Incidents
                firestore.collection("incidents")
                    .whereEqualTo("reportedBy", currentUser.uid)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        _uiState.value = _uiState.value.copy(
                            totalIncidents = snapshot.size()
                        )
                    }

                // Total Requests
                firestore.collection("requests")
                    .whereEqualTo("requestedBy", currentUser.uid)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        _uiState.value = _uiState.value.copy(
                            totalRequests = snapshot.size()
                        )
                    }

                // Total Emergency Contacts
                firestore.collection("emergency_contacts")
                    .get()
                    .addOnSuccessListener { snapshot ->
                        _uiState.value = _uiState.value.copy(
                            totalEmergencyContacts = snapshot.size()
                        )
                    }

                // Total Resources (all available resources)
                firestore.collection("resources")
                    .get()
                    .addOnSuccessListener { snapshot ->
                        _uiState.value = _uiState.value.copy(
                            totalResources = snapshot.size(),
                            loading = false
                        )
                        _isLoading.value = false
                    }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = "Failed to fetch dashboard stats: ${e.message}"
                )
                _isLoading.value = false
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        auth.signOut()
        onComplete()
    }
}
