package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Request
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RequestDetailsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _request = MutableStateFlow<Request?>(null)
    val request: StateFlow<Request?> = _request

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    fun loadRequest(requestId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = ""
            try {
                firestore.collection("requests").document(requestId)
                    .get()
                    .addOnSuccessListener { doc ->
                        val req = doc.toObject(Request::class.java)?.apply { id = doc.id }
                        if (req != null) {
                            _request.value = req
                        } else {
                            _error.value = "Request not found"
                        }
                        _isLoading.value = false
                    }
                    .addOnFailureListener { e ->
                        if (e.message?.contains("PERMISSION_DENIED") == true) {
                            _error.value = "You do not have permission to view this request."
                        } else {
                            _error.value = e.localizedMessage ?: "Failed to load request"
                        }
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unknown error"
                _isLoading.value = false
            }
        }
    }
}
