package com.example.disasterreliefmanagementsystem.viewmodel.user

import androidx.lifecycle.ViewModel
import com.example.disasterreliefmanagementsystem.model.EmergencyContact
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class EmergencyContactsViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _contacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val contacts: StateFlow<List<EmergencyContact>> = _contacts

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadContacts() {
        firestore.collection("emergency_contacts")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _error.value = e.localizedMessage
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.map { doc ->
                    EmergencyContact(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: "",
                        location = doc.getString("location") ?: ""
                    )
                } ?: emptyList()

                _contacts.value = list
            }
    }
}
