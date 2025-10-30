package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.User
import com.example.disasterreliefmanagementsystem.repository.VolunteerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageVolunteersViewModel @Inject constructor(
    private val repository: VolunteerRepository
) : ViewModel() {

    private val _volunteers = MutableStateFlow<List<User>>(emptyList())
    val volunteers: StateFlow<List<User>> = _volunteers

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchVolunteers()
    }

    fun fetchVolunteers() {
        viewModelScope.launch {
            try {
                _volunteers.value = repository.getVolunteers()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun addVolunteer(user: User, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val id = repository.addVolunteer(user)
                fetchVolunteers()
                onResult(true, "TempPassword123") // Replace with generated password logic if needed
            } catch (e: Exception) {
                _error.value = e.localizedMessage
                onResult(false, null)
            }
        }
    }

    fun updateVolunteer(user: User, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.updateVolunteer(user)
                fetchVolunteers()
                onComplete()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }

    fun deleteVolunteer(id: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteVolunteer(id)
                fetchVolunteers()
                onComplete()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            }
        }
    }
}
