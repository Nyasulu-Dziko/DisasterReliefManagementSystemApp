package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Incident
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageIncidentsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _incidents = MutableStateFlow<List<Incident>>(emptyList())
    val incidents: StateFlow<List<Incident>> = _incidents

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var listener: ListenerRegistration? = null

    init {
        fetchIncidents()
    }

    private fun fetchIncidents() {
        _loading.value = true
        _error.value = null

        listener = firestore.collection("incidents")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    _error.value = "Failed to load incidents: ${exception.message}"
                    _loading.value = false
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        Incident(
                            id = doc.id,
                            title = doc.getString("title") ?: "No title",
                            description = doc.getString("description") ?: "No description",
                            reportedBy = doc.getString("reportedBy") ?: "Unknown"
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                _incidents.value = list
                _loading.value = false
            }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove() // Detach Firestore listener
    }
}
