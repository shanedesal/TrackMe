package com.newme.trackme.di

import android.content.Context
import androidx.room.Room
import com.newme.trackme.data.local.dao.ScreenTimeDao
import com.newme.trackme.data.local.dao.StepsDao
import com.newme.trackme.data.local.dao.UserProfileDao
import com.newme.trackme.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "trackme_db"
        )
            .fallbackToDestructiveMigration()   // swap for proper migrations in production
            .build()

    @Provides
    @Singleton
    fun provideScreenTimeDao(db: AppDatabase): ScreenTimeDao = db.screenTimeDao()

    @Provides
    @Singleton
    fun provideStepsDao(db: AppDatabase): StepsDao = db.stepsDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(db: AppDatabase): UserProfileDao = db.userProfileDao()
}