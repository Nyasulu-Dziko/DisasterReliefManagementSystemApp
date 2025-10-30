package com.example.disasterreliefmanagementsystem.model

data class Report(
    val id: String? = null,
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val photoUrl: String? = null,
    val userId: String = "",
    val timestamp: Long = 0L
)
