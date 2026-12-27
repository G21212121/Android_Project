package com.boulderingapp.di

import com.boulderingapp.data.repository.RoomAuthRepository
import com.boulderingapp.data.repository.RoomHomeRepository
import com.boulderingapp.data.repository.RoomProfileRepository
import com.boulderingapp.data.repository.RoomTrainingRepository
import com.boulderingapp.domain.repository.AuthRepository
import com.boulderingapp.domain.repository.HomeRepository
import com.boulderingapp.domain.repository.ProfileRepository
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Moduł Hilt wiążący interfejsy repozytoriów z implementacjami SQLite (Room).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: RoomAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindTrainingRepository(
        impl: RoomTrainingRepository
    ): TrainingRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: RoomProfileRepository
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        impl: RoomHomeRepository
    ): HomeRepository
}
