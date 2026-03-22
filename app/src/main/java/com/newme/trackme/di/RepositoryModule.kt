package com.newme.trackme.di

import com.newme.trackme.data.repository.AuthRepositoryImpl
import com.newme.trackme.data.repository.ScreenTimeRepositoryImpl
import com.newme.trackme.data.repository.StepsRepositoryImpl
import com.newme.trackme.domain.repository.AuthRepository
import com.newme.trackme.domain.repository.ScreenTimeRepository
import com.newme.trackme.domain.repository.StepsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindScreenTimeRepository(
        impl: ScreenTimeRepositoryImpl
    ): ScreenTimeRepository

    @Binds
    @Singleton
    abstract fun bindStepsRepository(
        impl: StepsRepositoryImpl
    ): StepsRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}