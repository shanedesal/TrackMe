package com.newme.trackme.data.local.dao

import androidx.room.*
import com.newme.trackme.data.local.entity.ScreenTimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenTimeDao {

    @Upsert
    suspend fun upsert(entity: ScreenTimeEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ScreenTimeEntity>)

    @Query("SELECT * FROM screen_time WHERE date = :date ORDER BY usageDurationMs DESC")
    fun getByDate(date: String): Flow<List<ScreenTimeEntity>>

    @Query("SELECT * FROM screen_time WHERE date BETWEEN :from AND :to ORDER BY date DESC")
    fun getByDateRange(from: String, to: String): Flow<List<ScreenTimeEntity>>

    @Query("SELECT SUM(usageDurationMs) FROM screen_time WHERE date = :date")
    fun getTotalDurationForDate(date: String): Flow<Long?>

    @Query("SELECT * FROM screen_time WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ScreenTimeEntity>

    @Query("UPDATE screen_time SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)

    @Query("DELETE FROM screen_time WHERE date < :cutoffDate")
    suspend fun deleteOlderThan(cutoffDate: String)
}