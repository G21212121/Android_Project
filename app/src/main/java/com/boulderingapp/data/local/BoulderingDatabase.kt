package com.boulderingapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.boulderingapp.data.local.converter.BoulderingTypeConverters
import com.boulderingapp.data.local.dao.TrainingContentDao
import com.boulderingapp.data.local.dao.TrainingPlanDao
import com.boulderingapp.data.local.dao.TrainingSessionDao
import com.boulderingapp.data.local.dao.UserDao
import com.boulderingapp.data.local.entity.BodyWeightEntryEntity
import com.boulderingapp.data.local.entity.BoulderRouteEntity
import com.boulderingapp.data.local.entity.ExerciseEntity
import com.boulderingapp.data.local.entity.ExerciseSeriesEntity
import com.boulderingapp.data.local.entity.HangboardExerciseEntity
import com.boulderingapp.data.local.entity.LocalSessionEntity
import com.boulderingapp.data.local.entity.RouteMediaEntity
import com.boulderingapp.data.local.entity.RouteTagEntity
import com.boulderingapp.data.local.entity.TrainingPlanEntity
import com.boulderingapp.data.local.entity.TrainingSectionEntity
import com.boulderingapp.data.local.entity.TrainingSessionEntity
import com.boulderingapp.data.local.entity.UserEntity
import com.boulderingapp.data.local.mapper.TrainingSectionsBundle
import com.boulderingapp.data.local.mapper.toEntitiesBundle
import com.boulderingapp.data.local.mapper.toEntity
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSession

/**
 * Lokalna baza danych SQLite (Room) przechowująca konta (login, hash hasła, sól, avatar, BW),
 * historię wagi, plany treningowe, aktywne i zakończone sesje, drogi, tagi, media oraz ustawienia.
 * TODO: Przed wydaniem produkcyjnym włączyć exportSchema = true i dodać migracje.
 */
@Database(
    entities = [
        UserEntity::class,
        LocalSessionEntity::class,
        BodyWeightEntryEntity::class,
        TrainingPlanEntity::class,
        TrainingSessionEntity::class,
        TrainingSectionEntity::class,
        BoulderRouteEntity::class,
        RouteTagEntity::class,
        RouteMediaEntity::class,
        ExerciseEntity::class,
        HangboardExerciseEntity::class,
        ExerciseSeriesEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(BoulderingTypeConverters::class)
abstract class BoulderingDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun trainingPlanDao(): TrainingPlanDao
    abstract fun trainingSessionDao(): TrainingSessionDao
    abstract fun trainingContentDao(): TrainingContentDao

    suspend fun saveSessionWithDetails(
        userId: String,
        session: TrainingSession,
        updatedAtMillis: Long = System.currentTimeMillis()
    ) {
        val bundle = session.sections.toEntitiesBundle(sessionId = session.id)
        withTransaction {
            val resolvedPlanId = session.planId?.takeIf { planId ->
                trainingPlanDao().planExists(planId)
            }
            val sessionEntity = session
                .copy(planId = resolvedPlanId)
                .toEntity(userId = userId, updatedAtMillis = updatedAtMillis)
            trainingSessionDao().upsertSession(sessionEntity)
            trainingContentDao().deleteSectionsBySessionId(session.id)
            insertBundle(trainingContentDao(), bundle)
        }
    }

    suspend fun savePlanWithDetails(
        userId: String,
        plan: TrainingPlan
    ) {
        val planEntity = plan.toEntity(userId = userId)
        val bundle = plan.sections.toEntitiesBundle(planId = plan.id)
        withTransaction {
            trainingPlanDao().upsertPlan(planEntity)
            trainingContentDao().deleteSectionsByPlanId(plan.id)
            insertBundle(trainingContentDao(), bundle)
        }
    }

    private suspend fun insertBundle(
        contentDao: TrainingContentDao,
        bundle: TrainingSectionsBundle
    ) {
        if (bundle.sections.isNotEmpty()) contentDao.insertSections(bundle.sections)
        if (bundle.routes.isNotEmpty()) contentDao.insertRoutes(bundle.routes)
        if (bundle.tags.isNotEmpty()) contentDao.insertRouteTags(bundle.tags)
        if (bundle.media.isNotEmpty()) contentDao.insertRouteMedia(bundle.media)
        if (bundle.exercises.isNotEmpty()) contentDao.insertExercises(bundle.exercises)
        if (bundle.hangboardExercises.isNotEmpty()) contentDao.insertHangboardExercises(bundle.hangboardExercises)
        if (bundle.series.isNotEmpty()) contentDao.insertSeries(bundle.series)
    }

    companion object {
        const val DATABASE_NAME = "bouldering_app.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE training_plans ADD COLUMN scheduledDays TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercise_series ADD COLUMN isCompleted INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
