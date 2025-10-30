package com.example.disasterreliefmanagementsystem.model

data class Request(
    var id: String = "",
    val title: String = "",
    val userId: String = "",
    val userName: String = "",
    val need: String = "",                 // e.g. "Water", "Medical Aid"
    val description: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val location: String = "",
    val date: String = "",
    val reportedBy: String = "",// Human-readable location name
    val status: String = "Pending"         // e.g. Pending, Approved, Rejected, Fulfilled
)
