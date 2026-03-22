package com.newme.trackme.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "steps")
data class StepsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,           // "yyyy-MM-dd"
    val stepCount: Int,
    val isSynced: Boolean = false
)
