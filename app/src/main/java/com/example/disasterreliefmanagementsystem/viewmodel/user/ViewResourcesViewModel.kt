package com.example.disasterreliefmanagementsystem.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ViewResourcesViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _resources = MutableStateFlow<List<Resource>>(emptyList())
    val resources: StateFlow<List<Resource>> = _resources.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var listenerRegistration: ListenerRegistration? = null

    /** Start listening for real-time resource updates */
    fun loadResources() {
        _isLoading.value = true

        listenerRegistration?.remove() // Remove old listener if active
        listenerRegistration = firestore.collection("resources")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _error.value = e.localizedMessage
                    _isLoading.value = false
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.map { doc ->
                    Resource(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        type = doc.getString("type") ?: "",
                        quantity = (doc.getLong("quantity") ?: 0L).toInt(),
                        location = doc.getString("location") ?: ""
                    )
                } ?: emptyList()

                _resources.value = list
                _isLoading.value = false
            }
    }

    /** Clear Firestore listener on cleanup */
    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }

    fun clearError() {
        _error.value = null
    }
}
