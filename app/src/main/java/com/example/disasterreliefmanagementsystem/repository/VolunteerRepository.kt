package com.example.disasterreliefmanagementsystem.repository

import com.example.disasterreliefmanagementsystem.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VolunteerRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val collection = firestore.collection("users")

    suspend fun getVolunteers(): List<User> {
        val snapshot = collection.whereEqualTo("role", "VOLUNTEER").get().await()
        return snapshot.documents.map { doc ->
            User(
                id = doc.id,
                displayName = doc.getString("displayName"),
                email = doc.getString("email"),
                role = doc.getString("role") ?: "USER"
            )
        }
    }

    suspend fun addVolunteer(user: User): String {
        val docRef = collection.document()
        val data = mapOf(
            "displayName" to user.displayName,
            "email" to user.email,
            "role" to "VOLUNTEER"
        )
        docRef.set(data).await()
        return docRef.id
    }

    suspend fun updateVolunteer(user: User) {
        val data = mapOf(
            "displayName" to user.displayName,
            "email" to user.email
        )
        collection.document(user.id).update(data).await()
    }

    suspend fun deleteVolunteer(id: String) {
        collection.document(id).delete().await()
    }
}
