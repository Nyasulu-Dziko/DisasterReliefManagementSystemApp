package com.example.disasterreliefmanagementsystem.data.local.entity

// UserEntity.kt
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val role: String
)

