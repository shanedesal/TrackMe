package com.newme.trackme.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "screen_time")
data class ScreenTimeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageName: String,
    val appLabel: String,
    val usageDurationMs: Long,
    val date: String,           // "yyyy-MM-dd"
    val lastTimeUsed: Long,     // epoch ms
    val isSynced: Boolean = false
)