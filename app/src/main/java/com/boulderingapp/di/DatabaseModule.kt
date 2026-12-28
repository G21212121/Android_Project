package com.boulderingapp.di

import android.content.Context
import androidx.room.Room
import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.dao.TrainingContentDao
import com.boulderingapp.data.local.dao.TrainingPlanDao
import com.boulderingapp.data.local.dao.TrainingSessionDao
import com.boulderingapp.data.local.dao.UserDao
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
    fun provideBoulderingDatabase(
        @ApplicationContext context: Context
    ): BoulderingDatabase = Room.databaseBuilder(
        context,
        BoulderingDatabase::class.java,
        BoulderingDatabase.DATABASE_NAME
    )
        .addMigrations(BoulderingDatabase.MIGRATION_1_2)
        .build()

    @Provides
    fun provideUserDao(database: BoulderingDatabase): UserDao =
        database.userDao()

    @Provides
    fun provideTrainingPlanDao(database: BoulderingDatabase): TrainingPlanDao =
        database.trainingPlanDao()

    @Provides
    fun provideTrainingSessionDao(database: BoulderingDatabase): TrainingSessionDao =
        database.trainingSessionDao()

    @Provides
    fun provideTrainingContentDao(database: BoulderingDatabase): TrainingContentDao =
        database.trainingContentDao()
}
