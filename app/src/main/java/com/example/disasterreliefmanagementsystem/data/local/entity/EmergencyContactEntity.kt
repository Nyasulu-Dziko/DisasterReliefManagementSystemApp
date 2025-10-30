package com.example.disasterreliefmanagementsystem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val location: String,
    val organization: String,
    val synced: Boolean = false // must match DAO/Worker expectations
)
