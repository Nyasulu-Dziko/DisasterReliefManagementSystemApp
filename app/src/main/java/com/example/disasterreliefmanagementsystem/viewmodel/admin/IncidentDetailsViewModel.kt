package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Incident
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class IncidentDetailsViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()

    private val _incident = MutableStateFlow<Incident?>(null)
    val incident: StateFlow<Incident?> = _incident

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadIncidentById(incidentId: String) {
        viewModelScope.launch {
            try {
                val doc = firestore.collection("incidents").document(incidentId).get().await()
                if (doc.exists()) {
                    _incident.value = doc.toObject(Incident::class.java)?.copy(id = doc.id)
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun updateStatus(incidentId: String, newStatus: String) {
        viewModelScope.launch {
            try {
                firestore.collection("incidents").document(incidentId)
                    .update("status", newStatus)
                    .await()
                _incident.value = _incident.value?.copy(status = newStatus)
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun deleteIncident(incidentId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            try {
                firestore.collection("incidents").document(incidentId).delete().await()
                onDeleted()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }
}
