package com.example.disasterreliefmanagementsystem.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.disasterreliefmanagementsystem.data.local.entity.IncidentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncident(incident: IncidentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(incidents: List<IncidentEntity>)

    @Update
    suspend fun updateIncident(incident: IncidentEntity) // <-- ADD THIS

    @Delete
    suspend fun deleteIncident(incident: IncidentEntity) // <-- ADD THIS

    @Query("SELECT COUNT(*) FROM incidents")
    suspend fun getIncidentCount(): Int

    @Query("SELECT * FROM incidents WHERE synced = 0")
    suspend fun getUnsyncedIncidents(): List<IncidentEntity>

    @Query("SELECT * FROM incidents")
    fun getAllIncidents(): Flow<List<IncidentEntity>>

    @Query("DELETE FROM incidents")
    suspend fun clearAllIncidents()
}
