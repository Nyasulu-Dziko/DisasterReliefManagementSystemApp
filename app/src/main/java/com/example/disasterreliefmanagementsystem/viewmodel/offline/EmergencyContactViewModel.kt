package com.example.disasterreliefmanagementsystem.viewmodel.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.data.local.dao.EmergencyContactDao
import com.example.disasterreliefmanagementsystem.data.local.entity.EmergencyContactEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.*

class EmergencyContactViewModel(
    private val dao: EmergencyContactDao
) : ViewModel() {

    // Flow of all contacts
    val contacts: Flow<List<EmergencyContactEntity>> = dao.getAllContacts()

    // Add or update a contact
    fun addOrUpdateContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            if (contactExists(contact.id)) {
                dao.updateContact(contact)
            } else {
                dao.insertContact(contact)
            }
            // optionally sync to Firestore here
        }
    }

    private suspend fun contactExists(id: String): Boolean {
        return dao.getContactById(id) != null
    }

    // Get a single contact by ID
    suspend fun getContactById(id: String): EmergencyContactEntity? {
        return dao.getContactById(id)
    }

    // Generate a new unique ID for new contacts
    fun generateNewId(): String = UUID.randomUUID().toString()

    // Delete a contact
    fun deleteContact(contact: EmergencyContactEntity) {
        viewModelScope.launch { dao.deleteContact(contact) }
    }
}
