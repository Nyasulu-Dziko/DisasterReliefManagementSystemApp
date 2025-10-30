package com.example.disasterreliefmanagementsystem.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.Request
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.*

@HiltViewModel
class ViewRequestsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _requests = MutableStateFlow<List<Request>>(emptyList())
    val requests: StateFlow<List<Request>> = _requests

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    /** Fetch requests near the user's location within given radius (in km) */
    fun fetchNearbyRequests(userLat: Double, userLng: Double, radiusKm: Double = 10.0) {
        _isLoading.value = true
        firestore.collection("requests")
            .get()
            .addOnSuccessListener { snapshot ->
                val allRequests = snapshot.toObjects(Request::class.java)
                val nearby = allRequests.filter { request ->
                    if (request.latitude != null && request.longitude != null) {
                        distanceBetween(
                            userLat, userLng,
                            request.latitude!!, request.longitude!!
                        ) <= radiusKm
                    } else false
                }
                _requests.value = nearby
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                _error.value = e.message ?: "Failed to fetch requests"
                _isLoading.value = false
            }
    }

    /** Haversine formula to calculate distance between 2 coordinates in km */
    private fun distanceBetween(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val R = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }
    fun loadNearbyRequests(userLat: Double, userLng: Double, radiusKm: Double = 10.0) {
        _isLoading.value = true
        firestore.collection("requests")
            .get()
            .addOnSuccessListener { snapshot ->
                val allRequests = snapshot.toObjects(Request::class.java)
                val nearby = allRequests.filter { request ->
                    if (request.latitude != null && request.longitude != null) {
                        distanceBetween(
                            userLat, userLng,
                            request.latitude!!, request.longitude!!
                        ) <= radiusKm
                    } else false
                }
                _requests.value = nearby
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                _error.value = e.message ?: "Failed to fetch requests"
                _isLoading.value = false
            }
    }

}
