package com.example.disasterreliefmanagementsystem.repository

import android.util.Log
import com.example.disasterreliefmanagementsystem.data.local.AppDatabase
import com.example.disasterreliefmanagementsystem.data.local.entity.RequestEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class RequestRepository(
    private val db: AppDatabase,
    private val firestore: FirebaseFirestore
) {

    // Room Flow
    val requests: Flow<List<RequestEntity>> = db.requestDao().getAllRequests()

    // Add a request (offline + online)
    suspend fun addRequest(request: RequestEntity) {
        // Insert locally (Room)
        db.requestDao().insertRequest(request)

        // Try uploading to Firestore
        try {
            firestore.collection("requests")
                .document(request.id)
                .set(request)
                .await() // ✅ suspend-friendly
        } catch (e: Exception) {
            Log.e("RequestRepo", "Failed to upload request: ${e.message}")
        }
    }

    // Sync all requests from Firestore into Room
    suspend fun syncRequests() {
        try {
            val snapshot = firestore.collection("requests").get().await()
            snapshot.documents.forEach { doc ->
                doc.toObject(RequestEntity::class.java)?.let {
                    db.requestDao().insertRequest(it)
                }
            }
        } catch (e: Exception) {
            Log.e("RequestRepo", "Sync failed: ${e.message}")
        }
    }
}
