package com.example.disasterreliefmanagementsystem.model

data class AppUser(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: UserRole = UserRole.USER
)
