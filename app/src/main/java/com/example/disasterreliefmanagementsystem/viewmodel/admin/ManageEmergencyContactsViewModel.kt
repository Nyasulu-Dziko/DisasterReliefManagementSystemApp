package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.EmergencyContact
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class ManageEmergencyContactsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _contacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val contacts: StateFlow<List<EmergencyContact>> = _contacts.asStateFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadContacts()
    }

    fun loadContacts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = firestore.collection("emergency_contacts").get().await()
                val list = snapshot.documents.map { doc ->
                    EmergencyContact(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: "",
                        location = doc.getString("location") ?: ""
                    )
                }
                _contacts.value = list
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to fetch contacts"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getContactById(contactId: String): StateFlow<EmergencyContact?> {
        val contactState = MutableStateFlow<EmergencyContact?>(null)
        viewModelScope.launch {
            try {
                val doc = firestore.collection("emergency_contacts").document(contactId).get().await()
                if (doc.exists()) {
                    contactState.value = EmergencyContact(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: "",
                        location = doc.getString("location") ?: ""
                    )
                }
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to load contact"
            }
        }
        return contactState
    }

    suspend fun addContact(name: String, phone: String, location: String) {
        _isLoading.value = true
        try {
            val data = mapOf(
                "name" to name,
                "phone" to phone,
                "location" to location
            )
            firestore.collection("emergency_contacts").add(data).await()
            loadContacts()
        } catch (e: Exception) {
            _error.value = e.localizedMessage ?: "Failed to add contact"
        } finally {
            _isLoading.value = false
        }
    }

    private suspend fun updateContact(contactId: String, name: String, phone: String, location: String) {
        _isLoading.value = true
        try {
            val data = mapOf(
                "name" to name,
                "phone" to phone,
                "location" to location
            )
            firestore.collection("emergency_contacts").document(contactId).set(data).await()
            loadContacts()
        } catch (e: Exception) {
            _error.value = e.localizedMessage ?: "Failed to update contact"
        } finally {
            _isLoading.value = false
        }
    }

    fun saveContact(contactId: String?, name: String, phone: String, location: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                if (contactId.isNullOrEmpty()) addContact(name, phone, location)
                else updateContact(contactId, name, phone, location)
                onComplete()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to save contact"
            }
        }
    }

    fun deleteContact(contactId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                firestore.collection("emergency_contacts").document(contactId).delete().await()
                loadContacts()
                onComplete()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Failed to delete contact"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setError(message: String) {
        _error.value = message
    }

    fun clearError() {
        _error.value = ""
    }
}
