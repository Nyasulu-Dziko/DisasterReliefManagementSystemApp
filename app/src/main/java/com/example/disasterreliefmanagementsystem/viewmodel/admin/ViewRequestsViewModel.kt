package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Request
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ViewRequestsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _requests = MutableStateFlow<List<Request>>(emptyList())
    val requests: StateFlow<List<Request>> = _requests

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    fun loadRequests() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = ""

            val currentUser = auth.currentUser
            if (currentUser == null) {
                _error.value = "You must be logged in."
                _isLoading.value = false
                return@launch
            }

            firestore.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { userDoc ->
                    val role = userDoc.getString("role")
                    // 🔹 Check role against uppercase "ADMIN"
                    if (role != "ADMIN") {
                        _error.value = "You do not have permission to view requests."
                        _isLoading.value = false
                        return@addOnSuccessListener
                    }

                    firestore.collection("requests")
                        .get()
                        .addOnSuccessListener { snapshot ->
                            val requestList = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(Request::class.java)?.copy(id = doc.id)
                            }
                            _requests.value = requestList
                            _isLoading.value = false
                        }
                        .addOnFailureListener { e ->
                            _error.value = e.localizedMessage ?: "Failed to load requests."
                            _isLoading.value = false
                        }
                }
                .addOnFailureListener { e ->
                    _error.value = e.localizedMessage ?: "Failed to verify admin access."
                    _isLoading.value = false
                }
        }
    }
}

