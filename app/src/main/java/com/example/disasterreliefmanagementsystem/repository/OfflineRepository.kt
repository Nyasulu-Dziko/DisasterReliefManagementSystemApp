package com.example.disasterreliefmanagementsystem.repository

import android.util.Log
import com.example.disasterreliefmanagementsystem.data.local.AppDatabase
import com.example.disasterreliefmanagementsystem.data.local.entity.IncidentEntity
import com.example.disasterreliefmanagementsystem.data.local.entity.RequestEntity
import com.example.disasterreliefmanagementsystem.data.local.entity.ResourceEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class OfflineRepository(private val db: AppDatabase, private val firestore: FirebaseFirestore) {

    // Requests
    val requests: Flow<List<RequestEntity>> = db.requestDao().getAllRequests()

    suspend fun addRequest(request: RequestEntity) {
        db.requestDao().insertRequest(request)
        try { firestore.collection("requests").document(request.id).set(request).await() }
        catch (e: Exception) { Log.e("Repo", "Request upload failed: ${e.message}") }
    }

    suspend fun updateRequest(request: RequestEntity) {
        db.requestDao().updateRequest(request)
        try { firestore.collection("requests").document(request.id).set(request).await() }
        catch (e: Exception) { Log.e("Repo", "Request update failed: ${e.message}") }
    }

    suspend fun deleteRequest(request: RequestEntity) {
        db.requestDao().deleteRequest(request)
        try { firestore.collection("requests").document(request.id).delete().await() }
        catch (e: Exception) { Log.e("Repo", "Request delete failed: ${e.message}") }
    }

    suspend fun clearAllRequests() {
        db.requestDao().clearAllRequests()
    }

    // Incidents
    val incidents: Flow<List<IncidentEntity>> = db.incidentDao().getAllIncidents()

    suspend fun addIncident(incident: IncidentEntity) {
        db.incidentDao().insertIncident(incident)
        try { firestore.collection("incidents").document(incident.id).set(incident).await() }
        catch (e: Exception) { Log.e("Repo", "Incident upload failed: ${e.message}") }
    }

    suspend fun updateIncident(incident: IncidentEntity) {
        db.incidentDao().updateIncident(incident)
        try { firestore.collection("incidents").document(incident.id).set(incident).await() }
        catch (e: Exception) { Log.e("Repo", "Incident update failed: ${e.message}") }
    }

    suspend fun deleteIncident(incident: IncidentEntity) {
        db.incidentDao().deleteIncident(incident)
        try { firestore.collection("incidents").document(incident.id).delete().await() }
        catch (e: Exception) { Log.e("Repo", "Incident delete failed: ${e.message}") }
    }

    suspend fun clearAllIncidents() {
        db.incidentDao().clearAllIncidents()
    }

    // Resources
    val resources: Flow<List<ResourceEntity>> = db.resourceDao().getAllResources()

    suspend fun addResource(resource: ResourceEntity) {
        db.resourceDao().insertResource(resource)
        try { firestore.collection("resources").document(resource.id).set(resource).await() }
        catch (e: Exception) { Log.e("Repo", "Resource upload failed: ${e.message}") }
    }

    suspend fun updateResource(resource: ResourceEntity) {
        db.resourceDao().updateResource(resource)
        try { firestore.collection("resources").document(resource.id).set(resource).await() }
        catch (e: Exception) { Log.e("Repo", "Resource update failed: ${e.message}") }
    }

    suspend fun deleteResource(resource: ResourceEntity) {
        db.resourceDao().deleteResource(resource)
        try { firestore.collection("resources").document(resource.id).delete().await() }
        catch (e: Exception) { Log.e("Repo", "Resource delete failed: ${e.message}") }
    }

    // In OfflineRepository
    suspend fun getResourceById(id: String): ResourceEntity? {
        return db.resourceDao().getResourceById(id)
    }

    suspend fun clearAllResources() {
        db.resourceDao().clearAllResources()
    }

    // Sync all from Firestore
    suspend fun syncAll() {
        try {
            firestore.collection("requests").get().await().documents.forEach { doc ->
                doc.toObject(RequestEntity::class.java)?.let { db.requestDao().insertRequest(it) }
            }

            firestore.collection("incidents").get().await().documents.forEach { doc ->
                doc.toObject(IncidentEntity::class.java)?.let { db.incidentDao().insertIncident(it) }
            }

            firestore.collection("resources").get().await().documents.forEach { doc ->
                doc.toObject(ResourceEntity::class.java)?.let { db.resourceDao().insertResource(it) }
            }
        } catch (e: Exception) {
            Log.e("Repo", "Sync failed: ${e.message}")
        }
    }
}
