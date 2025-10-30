package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Request
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageRequestsViewModel @Inject constructor(
    private val db: FirebaseFirestore
) : ViewModel() {

    private val _requests = MutableStateFlow<List<Request>>(emptyList())
    val requests: StateFlow<List<Request>> get() = _requests

    private val _error = MutableStateFlow<String>("")
    val error: StateFlow<String> get() = _error

    // Listen to requests collection in real-time
    fun loadRequests() {
        viewModelScope.launch {
            try {
                db.collection("requests")
                    .addSnapshotListener { snapshot, exception ->
                        if (exception != null) {
                            _error.value = "Failed to load requests: ${exception.message}"
                            return@addSnapshotListener
                        }

                        val loadedRequests = snapshot?.documents?.mapNotNull { doc ->
                            val request = doc.toObject<Request>() ?: return@mapNotNull null
                            request.copy(id = doc.id)
                        } ?: emptyList()

                        _requests.value = loadedRequests
                    }
            } catch (e: Exception) {
                _error.value = "Error loading requests: ${e.message}"
            }
        }
    }
}
