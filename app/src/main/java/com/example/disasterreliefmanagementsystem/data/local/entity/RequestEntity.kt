package com.example.disasterreliefmanagementsystem.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "requests")
data class RequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val description: String,
    val status: String
)
