package com.newme.trackme.data.local.dao

import androidx.room.*
import com.newme.trackme.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Upsert
    suspend fun upsert(entity: UserProfileEntity)

    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()

    @Query("SELECT * FROM user_profile WHERE isSynced = 0")
    suspend fun getUnsynced(): List<UserProfileEntity>

    @Query("UPDATE user_profile SET isSynced = 1 WHERE userId = :userId")
    suspend fun markSynced(userId: String)
}