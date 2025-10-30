package com.example.disasterreliefmanagementsystem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.disasterreliefmanagementsystem.data.local.dao.RequestDao
import com.example.disasterreliefmanagementsystem.data.local.dao.UserDao
import com.example.disasterreliefmanagementsystem.data.local.dao.ResourceDao
import com.example.disasterreliefmanagementsystem.data.local.dao.IncidentDao
import com.example.disasterreliefmanagementsystem.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        ResourceEntity::class,
        IncidentEntity::class,
        RequestEntity::class, // ✅ Add this
        // Add other entities like EmergencyContactEntity if you have
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun resourceDao(): ResourceDao
    abstract fun incidentDao(): IncidentDao
    abstract fun requestDao(): RequestDao // ✅ Make sure DAO is here
}
