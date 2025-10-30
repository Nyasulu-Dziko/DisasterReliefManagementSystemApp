package com.example.disasterreliefmanagementsystem.viewmodel.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Resource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ResourceViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val _resources = MutableStateFlow<List<Resource>>(emptyList())
    val resources: StateFlow<List<Resource>> = _resources

    private val resourcesRef = db.collection("resources")

    init {
        fetchResources()
    }

    fun fetchResources() {
        resourcesRef.addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                _resources.value = snapshot.documents.mapNotNull { it.toObject(Resource::class.java)?.copy(id = it.id) }
            }
        }
    }

    fun addOrUpdateResource(resource: Resource) {
        viewModelScope.launch {
            if (resource.id?.isEmpty() == true) {
                resourcesRef.add(resource)
            } else {
                resourcesRef.document(resource.id.toString()).set(resource)
            }
        }
    }

    fun deleteResource(id: String) {
        viewModelScope.launch {
            resourcesRef.document(id).delete()
        }
    }

    fun getResourceById(id: String, onResult: (Resource?) -> Unit) {
        resourcesRef.document(id).get()
            .addOnSuccessListener { doc ->
                onResult(doc.toObject(Resource::class.java)?.copy(id = doc.id))
            }
            .addOnFailureListener { onResult(null) }
    }
}
