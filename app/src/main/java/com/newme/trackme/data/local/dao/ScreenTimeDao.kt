package com.newme.trackme.data.local.dao

import androidx.room.*
import com.newme.trackme.data.local.entity.ScreenTimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenTimeDao {

    @Upsert
    suspend fun upsert(entity: ScreenTimeEntity)

    @Query("""
    INSERT OR REPLACE INTO screen_time 
    (id, packageName, appLabel, usageDurationMs, date, lastTimeUsed, isSynced)
    VALUES (
        COALESCE((SELECT id FROM screen_time WHERE packageName = :packageName AND date = :date), 0),
        :packageName, :appLabel, :usageDurationMs, :date, :lastTimeUsed, :isSynced
    )
""")
    suspend fun upsertByPackageAndDate(
        packageName: String,
        appLabel: String,
        usageDurationMs: Long,
        date: String,
        lastTimeUsed: Long,
        isSynced: Boolean
    )

    @Query("SELECT * FROM screen_time WHERE date = :date AND usageDurationMs > 0 ORDER BY usageDurationMs DESC")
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

    @Query("DELETE FROM screen_time WHERE date != :today")
    suspend fun deleteOtherThanToday(today: String)
}