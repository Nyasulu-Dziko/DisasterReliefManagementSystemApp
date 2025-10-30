package com.example.disasterreliefmanagementsystem.model

data class User(
    val id: String = "",
    val displayName: String? = null,
    val email: String? = null,
    val role: String? = null,
    val fcmToken: String? = null
)
