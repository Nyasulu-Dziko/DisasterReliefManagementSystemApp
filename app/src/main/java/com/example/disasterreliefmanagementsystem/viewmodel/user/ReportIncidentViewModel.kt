package com.example.disasterreliefmanagementsystem.viewmodel.user

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportIncidentViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    /** Submit a reported incident */
    fun submitIncident(
        title: String,
        description: String,
        reportedBy: String,
        location: String,
        photoUri: Uri?,
        onComplete: () -> Unit = {}
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            _error.value = "User not authenticated"
            return
        }

        if (title.isBlank() || description.isBlank() || location.isBlank()) {
            _error.value = "Please fill all fields"
            return
        }

        _isLoading.value = true

        val incident = hashMapOf(
            "title" to title,
            "description" to description,
            "location" to location,
            "userId" to uid,
            "status" to "Reported",
            "timestamp" to System.currentTimeMillis()
        )

        viewModelScope.launch {
            firestore.collection("incidents")
                .add(incident)
                .addOnSuccessListener {
                    _isLoading.value = false
                    _error.value = ""
                    onComplete()
                }
                .addOnFailureListener { e ->
                    _isLoading.value = false
                    _error.value = e.localizedMessage ?: "Failed to submit incident"
                }
        }
    }

    fun clearError() {
        _error.value = ""
    }
}
