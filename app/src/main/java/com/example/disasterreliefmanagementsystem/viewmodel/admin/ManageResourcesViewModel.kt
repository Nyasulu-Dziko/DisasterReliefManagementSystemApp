package com.example.disasterreliefmanagementsystem.viewmodel.admin

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.disasterreliefmanagementsystem.data.local.dao.ResourceDao
import com.example.disasterreliefmanagementsystem.data.work.ResourceSyncWorker
import com.example.disasterreliefmanagementsystem.model.Resource
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageResourcesViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val resourceDao: ResourceDao
) : ViewModel() {

    private val _resources = MutableStateFlow<List<Resource>>(emptyList())
    val resources: StateFlow<List<Resource>> = _resources.asStateFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadResources()
    }

    /** Load all resources from Firestore */
    fun loadResources() {
        viewModelScope.launch {
            _isLoading.value = true
            firestore.collection("resources")
                .get()
                .addOnSuccessListener { snapshot ->
                    val list = snapshot.documents.map { doc ->
                        Resource(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            quantity = doc.getLong("quantity")?.toInt() ?: 0,
                            type = doc.getString("type") ?: "",
                            location = doc.getString("location") ?: ""
                        )
                    }
                    _resources.value = list
                    _isLoading.value = false
                }
                .addOnFailureListener { e ->
                    _error.value = e.localizedMessage ?: "Failed to fetch resources"
                    _isLoading.value = false
                }
        }
    }

    /** Add new resource to Firestore */
    fun addResource(
        name: String,
        quantityStr: String,
        type: String,
        location: String,
        onComplete: () -> Unit = {}
    ) {
        val quantity = quantityStr.toIntOrNull()
        if (quantity == null) {
            _error.value = "Quantity must be a number"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val data = mapOf(
                "name" to name,
                "quantity" to quantity,
                "type" to type,
                "location" to location
            )
            firestore.collection("resources")
                .add(data)
                .addOnSuccessListener {
                    loadResources()
                    onComplete()
                }
                .addOnFailureListener { e ->
                    _error.value = e.localizedMessage ?: "Failed to add resource"
                    _isLoading.value = false
                }
        }
    }

    /** Update existing resource */
    fun updateResource(
        resourceId: String,
        name: String,
        quantityStr: String,
        type: String,
        location: String,
        onComplete: () -> Unit = {}
    ) {
        val quantity = quantityStr.toIntOrNull()
        if (quantity == null) {
            _error.value = "Quantity must be a number"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val data = mapOf(
                "name" to name,
                "quantity" to quantity,
                "type" to type,
                "location" to location
            )
            firestore.collection("resources")
                .document(resourceId)
                .set(data)
                .addOnSuccessListener {
                    loadResources()
                    onComplete()
                }
                .addOnFailureListener { e ->
                    _error.value = e.localizedMessage ?: "Failed to update resource"
                    _isLoading.value = false
                }
        }
    }

    /** Unified saveResource (Add or Update) */
    fun saveResource(
        resourceId: String,
        name: String,
        quantityStr: String,
        type: String,
        location: String,
        onComplete: () -> Unit
    ) {
        if (resourceId.isEmpty()) {
            addResource(name, quantityStr, type, location, onComplete)
        } else {
            updateResource(resourceId, name, quantityStr, type, location, onComplete)
        }
    }

    /** Delete resource by ID */
    fun deleteResource(resourceId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            firestore.collection("resources")
                .document(resourceId)
                .delete()
                .addOnSuccessListener {
                    loadResources()
                    onComplete()
                }
                .addOnFailureListener { e ->
                    _error.value = e.localizedMessage ?: "Failed to delete resource"
                    _isLoading.value = false
                }
        }
    }

    /** Sync local Room database with server */
    fun enqueueResourceSync(context: Context) {
        val workRequest = OneTimeWorkRequestBuilder<ResourceSyncWorker>().build()
        WorkManager.getInstance(context).enqueue(workRequest)
    }

    fun setError(message: String) {
        _error.value = message
    }

    fun clearError() {
        _error.value = ""
    }
}
