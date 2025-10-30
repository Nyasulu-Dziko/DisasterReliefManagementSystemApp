package com.example.disasterreliefmanagementsystem.model

data class Incident(
    val id: String = "",
    val title: String = "",
    val reportedBy: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val description: String = "",
    val location: String = "",
    val timestamp: Long = 0L,
    val status: String = "Pending",
    val imageUrl: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
