package com.newme.trackme.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val userId: String,         // matches Supabase auth UUID
    val email: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val createdAt: Long,        // epoch ms
    val isSynced: Boolean = false
)