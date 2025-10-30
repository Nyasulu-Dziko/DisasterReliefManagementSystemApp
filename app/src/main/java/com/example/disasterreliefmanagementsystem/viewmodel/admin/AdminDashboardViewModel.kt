package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.data.local.AppDatabase
import com.example.disasterreliefmanagementsystem.data.local.entity.IncidentEntity
import com.example.disasterreliefmanagementsystem.data.local.entity.ResourceEntity
import com.example.disasterreliefmanagementsystem.data.local.entity.UserEntity
import com.example.disasterreliefmanagementsystem.navigation.AdminRoutes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ---------- UI State ----------
data class AdminDashboardUIState(
    val totalUsers: Int = 0,
    val totalAdmins: Int = 0,
    val totalVolunteers: Int = 0,
    val totalResources: Int = 0,
    val totalIncidents: Int = 0,
    val totalRequests: Int = 0,
    val totalEmergencyContact: Int = 0,
    val loading: Boolean = true,
    val error: String? = null
)

// ---------- ViewModel ----------
class AdminDashboardViewModel(
    private val db: AppDatabase? = null
) : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var userListener: ListenerRegistration? = null
    private var resourceListener: ListenerRegistration? = null
    private var incidentListener: ListenerRegistration? = null
    private var requestListener: ListenerRegistration? = null
    private var contactListener: ListenerRegistration? = null

    private val _uiState = MutableStateFlow(AdminDashboardUIState())
    val uiState: StateFlow<AdminDashboardUIState> = _uiState

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode

    init {
        checkAdmin()
        observeDashboardData()
        if (db != null) syncOfflineData()
    }

    private fun checkAdmin() {
        viewModelScope.launch {
            val currentUser = auth.currentUser
            _isAdmin.value = currentUser?.let {
                val doc = firestore.collection("users").document(it.uid).get().await()
                doc.getString("role") == "ADMIN"
            } ?: false
        }
    }

    private fun observeDashboardData() {
        _uiState.value = AdminDashboardUIState(loading = true)

        // Users
        userListener = firestore.collection("users")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(error = e.localizedMessage)
                    return@addSnapshotListener
                }
                val totalUsers = snapshot?.size() ?: 0
                val totalAdmins = snapshot?.documents?.count { it.getString("role") == "ADMIN" } ?: 0
                val totalVolunteers = snapshot?.documents?.count { it.getString("role") == "VOLUNTEER" } ?: 0
                _uiState.value = _uiState.value.copy(
                    totalUsers = totalUsers,
                    totalAdmins = totalAdmins,
                    totalVolunteers = totalVolunteers
                )
            }

        // Resources
        resourceListener = firestore.collection("resources")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                _uiState.value = _uiState.value.copy(totalResources = snapshot?.size() ?: 0)
            }

        // Incidents
        incidentListener = firestore.collection("incidents")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                _uiState.value = _uiState.value.copy(totalIncidents = snapshot?.size() ?: 0)
            }

        // Requests
        requestListener = firestore.collection("requests")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                _uiState.value = _uiState.value.copy(totalRequests = snapshot?.size() ?: 0)
            }

        // Emergency Contacts
        contactListener = firestore.collection("emergency_contacts")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                _uiState.value = _uiState.value.copy(
                    totalEmergencyContact = snapshot?.size() ?: 0,
                    loading = false
                )
            }
    }

    private fun syncOfflineData() {
        viewModelScope.launch {
            try {
                // Fetch Firestore data
                val usersSnapshot = firestore.collection("users").get().await()
                val resourcesSnapshot = firestore.collection("resources").get().await()
                val incidentsSnapshot = firestore.collection("incidents").get().await()

                // Save to Room
                db?.userDao()?.insertAll(usersSnapshot.documents.map {
                    UserEntity(it.id, it.getString("role") ?: "User")
                })
                db?.resourceDao()?.insertAll(resourcesSnapshot.documents.map {
                    ResourceEntity(
                        id = it.id,
                        name = it.getString("name") ?: "Unknown",
                        quantity = it.getLong("quantity")?.toInt() ?: 0,
                        location = it.getString("location") ?: "Unknown",
                        imageUrl = it.getString("imageUrl") ?: null
                    )
                })
                db?.incidentDao()?.insertAll(incidentsSnapshot.documents.map {
                    IncidentEntity(
                        id = it.id,
                        description = it.getString("description") ?: "No description",
                        location = it.getString("location") ?: "Unknown",
                        timestamp = it.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                })

                _isOfflineMode.value = false
            } catch (e: Exception) {
                _isOfflineMode.value = true
                _uiState.value = _uiState.value.copy(error = e.message)
            }

            // Load counts from Room for offline support
            val totalUsers = db?.userDao()?.getUserCount() ?: 0
            val totalAdmins = db?.userDao()?.getRoleCount("ADMIN") ?: 0
            val totalVolunteers = db?.userDao()?.getRoleCount("VOLUNTEER") ?: 0
            val totalResources = db?.resourceDao()?.getResourceCount() ?: 0
            val totalIncidents = db?.incidentDao()?.getIncidentCount() ?: 0

            _uiState.value = _uiState.value.copy(
                totalUsers = totalUsers,
                totalAdmins = totalAdmins,
                totalVolunteers = totalVolunteers,
                totalResources = totalResources,
                totalIncidents = totalIncidents,
                loading = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        userListener?.remove()
        resourceListener?.remove()
        incidentListener?.remove()
        requestListener?.remove()
        contactListener?.remove()
    }

    fun getAdminTopBarTitle(route: String?): String {
        return when {
            route?.startsWith("admin_dashboard") == true -> "Admin Dashboard"
            route?.startsWith(AdminRoutes.MANAGE_RESOURCES) == true -> "Manage Resources"
            route?.startsWith(AdminRoutes.MANAGE_EMERGENCY_CONTACTS) == true -> "Emergency Contacts"
            route?.startsWith(AdminRoutes.VIEW_REQUESTS) == true -> "Manage Requests"
            route?.startsWith(AdminRoutes.MANAGE_INCIDENTS) == true -> "Reported Incidents"
            route?.startsWith(AdminRoutes.ADMIN_SETTINGS) == true -> "Admin Settings"
            else -> ""
        }
    }
}
