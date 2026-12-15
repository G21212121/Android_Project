package com.boulderingapp.di

import com.boulderingapp.data.repository.FakeHomeRepository
import com.boulderingapp.data.repository.FakeProfileRepository
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.repository.HomeRepository
import com.boulderingapp.domain.repository.ProfileRepository
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Moduł Hilt wiążący interfejsy repozytoriów z ich implementacjami.
 * Gdy pojawi się Room / backend, wystarczy podmienić tutaj implementację
 * bez zmieniania ViewModeli i ekranów.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTrainingRepository(
        impl: FakeTrainingRepository
    ): TrainingRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: FakeProfileRepository
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        impl: FakeHomeRepository
    ): HomeRepository
}
