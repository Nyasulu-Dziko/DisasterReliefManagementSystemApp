package com.example.disasterreliefmanagementsystem.repository

import com.example.disasterreliefmanagementsystem.model.Resource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ResourceRepository(private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {

    private val collection = firestore.collection("resources")

    suspend fun getAllResources(): List<Resource> {
        return try {
            collection.get().await().documents.map { doc ->
                Resource(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    type = doc.getString("type") ?: "",
                    quantity = doc.getLong("quantity")?.toInt() ?: 0
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addResource(resource: Resource): String {
        val docRef = collection.add(
            mapOf(
                "name" to resource.name,
                "type" to resource.type,
                "quantity" to resource.quantity
            )
        ).await()
        return docRef.id
    }

    suspend fun updateResource(resource: Resource) {
        resource.id?.let { id ->
            collection.document(id).set(
                mapOf(
                    "name" to resource.name,
                    "type" to resource.type,
                    "quantity" to resource.quantity
                )
            ).await()
        }
    }

    suspend fun deleteResource(id: String) {
        collection.document(id).delete().await()
    }
}
