package com.example.disasterreliefmanagementsystem.model

data class NotificationMessage(
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val targetRole: String = "ALL" // or "USER" / "ADMIN"
)
