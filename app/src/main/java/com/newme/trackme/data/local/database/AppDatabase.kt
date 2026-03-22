package com.newme.trackme.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.newme.trackme.data.local.dao.ScreenTimeDao
import com.newme.trackme.data.local.dao.StepsDao
import com.newme.trackme.data.local.dao.UserProfileDao
import com.newme.trackme.data.local.entity.ScreenTimeEntity
import com.newme.trackme.data.local.entity.StepsEntity
import com.newme.trackme.data.local.entity.UserProfileEntity

@Database(
    entities = [
        ScreenTimeEntity::class,
        StepsEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun screenTimeDao(): ScreenTimeDao
    abstract fun stepsDao(): StepsDao
    abstract fun userProfileDao(): UserProfileDao
}