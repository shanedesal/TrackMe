package com.newme.trackme.data.local.dao

import androidx.room.*
import com.newme.trackme.data.local.entity.StepsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StepsDao {

    @Upsert
    suspend fun upsert(entity: StepsEntity)

    @Query("SELECT * FROM steps WHERE date = :date LIMIT 1")
    fun getByDate(date: String): Flow<StepsEntity?>

    @Query("SELECT * FROM steps WHERE date BETWEEN :from AND :to ORDER BY date DESC")
    fun getByDateRange(from: String, to: String): Flow<List<StepsEntity>>

    @Query("SELECT * FROM steps WHERE isSynced = 0")
    suspend fun getUnsynced(): List<StepsEntity>

    @Query("UPDATE steps SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)
}