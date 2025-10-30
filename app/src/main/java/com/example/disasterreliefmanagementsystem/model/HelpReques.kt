package com.example.disasterreliefmanagementsystem.model

data class HelpRequest(
    val id: String = "",
    val userId: String = "",
    val location: String = "",
    val resourcesNeeded: List<String> = emptyList(),
    val date: Long = System.currentTimeMillis()
)
