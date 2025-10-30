package com.example.disasterreliefmanagementsystem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String = "Other",
    val quantity: Int,
    val location: String,
    val imageUrl: String? = null,
    val synced: Boolean = false
)



