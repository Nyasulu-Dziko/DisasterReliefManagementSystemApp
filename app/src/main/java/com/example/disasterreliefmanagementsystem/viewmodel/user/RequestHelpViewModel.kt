package com.example.disasterreliefmanagementsystem.viewmodel.user

import android.app.Activity
import android.content.Context
import android.location.Geocoder
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.utils.getCurrentLocation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*
import kotlin.collections.HashMap

class RequestHelpViewModel : ViewModel() {

    private val _latitude = MutableStateFlow<Double?>(null)
    val latitude: StateFlow<Double?> = _latitude

    private val _longitude = MutableStateFlow<Double?>(null)
    val longitude: StateFlow<Double?> = _longitude

    private val _locationAddress = MutableStateFlow("")
    val locationAddress: StateFlow<String> = _locationAddress

    private val _photoUri = MutableStateFlow<Uri?>(null)
    val photoUri: StateFlow<Uri?> = _photoUri

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // ---------------- Set Photo ----------------
    fun setPhoto(uri: Uri?) {
        _photoUri.value = uri
    }

    // ---------------- Fetch Location ----------------
    fun fetchLocation(
        context: Context,
        activity: Activity,
        fusedLocationClient: FusedLocationProviderClient
    ) {
        _isLoading.value = true
        try {
            getCurrentLocation(activity, fusedLocationClient) { lat, lng ->
                _latitude.value = lat
                _longitude.value = lng
                _locationAddress.value = latLngToAddress(context, lat, lng)
                _isLoading.value = false
            }
        } catch (e: Exception) {
            _error.value = "Failed to get location: ${e.message}"
            _isLoading.value = false
        }
    }

    private fun latLngToAddress(context: Context, lat: Double?, lng: Double?): String {
        return try {
            val geoCoder = Geocoder(context, Locale.getDefault())
            val addresses = geoCoder.getFromLocation(lat ?: 0.0, lng ?: 0.0, 1)
            if (!addresses.isNullOrEmpty()) addresses[0].getAddressLine(0) ?: "" else ""
        } catch (e: Exception) {
            ""
        }
    }

    // ---------------- OLD: Basic Request ----------------
    fun requestHelp(
        need: String,
        category: String,
        photoUri: Uri?,
        onSuccess: () -> Unit
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: run {
            _error.value = "User not logged in."
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val requestMap: HashMap<String, Any?> = hashMapOf(
                    "userId" to currentUser.uid,
                    "need" to need,
                    "category" to category,
                    "latitude" to latitude.value,
                    "longitude" to longitude.value,
                    "location" to locationAddress.value,
                    "timestamp" to System.currentTimeMillis()
                )

                if (photoUri != null) {
                    val storageRef =
                        storage.reference.child("request_photos/${currentUser.uid}_${System.currentTimeMillis()}.jpg")
                    storageRef.putFile(photoUri).addOnSuccessListener {
                        storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                            requestMap["photoUrl"] = downloadUri.toString()
                            saveRequestToFirestore(requestMap, onSuccess)
                        }.addOnFailureListener { e ->
                            _error.value = "Failed to get photo URL: ${e.message}"
                            _isLoading.value = false
                        }
                    }.addOnFailureListener { e ->
                        _error.value = "Failed to upload photo: ${e.message}"
                        _isLoading.value = false
                    }
                } else {
                    saveRequestToFirestore(requestMap, onSuccess)
                }

            } catch (e: Exception) {
                _error.value = "Failed to submit request: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // ---------------- NEW: Request with Details ----------------
    fun requestHelpWithDetails(
        title: String,
        description: String,
        reportedBy: String,
        date: String,
        need: String,
        category: String,
        photoUri: Uri?,
        onSuccess: () -> Unit
    ) {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: run {
            _error.value = "User not logged in."
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val requestMap: HashMap<String, Any?> = hashMapOf(
                    "userId" to currentUser.uid,
                    "title" to title,
                    "description" to description,
                    "reportedBy" to reportedBy,
                    "date" to date,
                    "need" to need,
                    "category" to category,
                    "latitude" to latitude.value,
                    "longitude" to longitude.value,
                    "location" to locationAddress.value,
                    "timestamp" to System.currentTimeMillis()
                )

                if (photoUri != null) {
                    val storageRef =
                        storage.reference.child("request_photos/${currentUser.uid}_${System.currentTimeMillis()}.jpg")
                    storageRef.putFile(photoUri).addOnSuccessListener {
                        storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                            requestMap["photoUrl"] = downloadUri.toString()
                            saveRequestToFirestore(requestMap, onSuccess)
                        }.addOnFailureListener { e ->
                            _error.value = "Failed to get photo URL: ${e.message}"
                            _isLoading.value = false
                        }
                    }.addOnFailureListener { e ->
                        _error.value = "Failed to upload photo: ${e.message}"
                        _isLoading.value = false
                    }
                } else {
                    saveRequestToFirestore(requestMap, onSuccess)
                }

            } catch (e: Exception) {
                _error.value = "Failed to submit request: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    private fun saveRequestToFirestore(
        requestMap: HashMap<String, Any?>,
        onSuccess: () -> Unit
    ) {
        firestore.collection("requests")
            .add(requestMap)
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess()
            }
            .addOnFailureListener { e ->
                _error.value = "Failed to submit request: ${e.message}"
                _isLoading.value = false
            }
    }
}
