package com.example.disasterreliefmanagementsystem.data.local.dao

import androidx.room.*
import com.example.disasterreliefmanagementsystem.data.local.entity.ResourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ResourceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(resources: List<ResourceEntity>)

    @Query("SELECT * FROM resources ORDER BY id DESC")
    fun getAllResources(): Flow<List<ResourceEntity>>

    @Update
    suspend fun updateResource(resource: ResourceEntity)

    @Delete
    suspend fun deleteResource(resource: ResourceEntity)

    @Query("DELETE FROM resources")
    suspend fun clearAllResources()

    @Query("SELECT COUNT(*) FROM resources")  // <-- match @Entity tableName
    suspend fun getResourceCount(): Int

    @Query("SELECT * FROM resources WHERE synced = 0")
    suspend fun getUnsyncedResources(): List<ResourceEntity>


    @Query("SELECT * FROM resources WHERE id = :id LIMIT 1")
    suspend fun getResourceById(id: String): ResourceEntity?
}
