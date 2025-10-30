package com.example.disasterreliefmanagementsystem.viewmodel.offline

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.data.local.entity.IncidentEntity
import com.example.disasterreliefmanagementsystem.repository.OfflineRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class IncidentViewModel(private val repo: OfflineRepository) : ViewModel() {

    // LiveData to observe incidents
    val incidents: LiveData<List<IncidentEntity>> = repo.incidents.asLiveData()

    // Add a new incident
    fun addIncident(incident: IncidentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.addIncident(incident)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Delete an incident
    fun deleteIncident(incident: IncidentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.deleteIncident(incident)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Update an existing incident
    fun updateIncident(incident: IncidentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.updateIncident(incident)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Optional: Clear all incidents
    fun clearAllIncidents() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repo.clearAllIncidents()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
