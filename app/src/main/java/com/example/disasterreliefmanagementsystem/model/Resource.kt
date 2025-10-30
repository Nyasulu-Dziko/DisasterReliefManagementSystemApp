package com.example.disasterreliefmanagementsystem.model

import com.google.firebase.firestore.DocumentId

data class Resource(
    @DocumentId
    val id: String? = null,  // Only @DocumentId here
    val name: String? = null,
    val quantity: Int? = 0,
    val type: String = "",
    val location: String? = null,
    val description: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
