package com.example.disasterreliefmanagementsystem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey val id: String,
    val description: String,
    val location: String,
    val timestamp: Long,
    val synced: Boolean = false // new field added
)

