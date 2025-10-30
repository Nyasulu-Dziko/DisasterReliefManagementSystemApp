package com.example.disasterreliefmanagementsystem.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.disasterreliefmanagementsystem.data.local.dao.ResourceDao
import com.example.disasterreliefmanagementsystem.data.local.entity.ResourceEntity
import com.google.firebase.firestore.FirebaseFirestore
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await

@HiltWorker
class ResourceSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val resourceDao: ResourceDao
) : CoroutineWorker(context, params) {

    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun doWork(): Result {
        return try {
            // Fetch unsynced resources from local DB
            val unsyncedResources = resourceDao.getUnsyncedResources()
            for (resource in unsyncedResources) {
                syncResourceToFirebase(resource)
            }
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    private suspend fun syncResourceToFirebase(resource: ResourceEntity) {
        // Prepare Firestore document
        val resourceData = mapOf(
            "id" to resource.id,
            "name" to resource.name,
            "type" to resource.type,
            "quantity" to resource.quantity,
            "location" to resource.location,
            "imageUrl" to resource.imageUrl
        )

        // Upload to Firestore
        firestore.collection("resources").document(resource.id).set(resourceData).await()

        // Mark as synced locally
        val syncedResource = resource.copy(synced = true)
        resourceDao.insertResource(syncedResource)
    }
}
