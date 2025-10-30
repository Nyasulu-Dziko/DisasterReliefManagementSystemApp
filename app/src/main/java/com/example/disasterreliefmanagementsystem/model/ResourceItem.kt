package com.example.disasterreliefmanagementsystem.model

import com.google.firebase.firestore.GeoPoint

data class ResourceItem(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val description: String = "",
    val quantity: Int = 0,
    val location: GeoPoint? = null,
    val contactPhone: String? = null
)
