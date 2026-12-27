package com.boulderingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.boulderingapp.data.local.entity.TrainingSessionEntity
import com.boulderingapp.data.local.entity.TrainingSessionWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingSessionDao {

    @Upsert
    suspend fun upsertSession(session: TrainingSessionEntity)

    @Transaction
    @Query(
        """
        SELECT * FROM training_sessions
        WHERE userId = :userId AND isFinished = 0
        ORDER BY startedAtMillis DESC
        LIMIT 1
        """
    )
    fun observeActiveSessionForUser(userId: String): Flow<TrainingSessionWithDetails?>

    @Transaction
    @Query(
        """
        SELECT * FROM training_sessions
        WHERE userId = :userId AND isFinished = 1
        ORDER BY startedAtMillis DESC
        """
    )
    fun observeFinishedSessionsForUser(userId: String): Flow<List<TrainingSessionWithDetails>>

    @Transaction
    @Query(
        """
        SELECT * FROM training_sessions
        WHERE userId = :userId AND isFinished = 1
          AND startedAtMillis >= :fromMillis AND startedAtMillis <= :toMillis
        ORDER BY startedAtMillis DESC
        """
    )
    fun observeFinishedSessionsInRange(
        userId: String,
        fromMillis: Long,
        toMillis: Long
    ): Flow<List<TrainingSessionWithDetails>>

    @Transaction
    @Query("SELECT * FROM training_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): TrainingSessionWithDetails?

    @Query(
        """
        UPDATE training_sessions
        SET isFinished = 1,
            durationSeconds = :durationSeconds,
            userBodyWeightKg = COALESCE(:userBodyWeightKg, userBodyWeightKg),
            updatedAtMillis = :updatedAtMillis
        WHERE id = :sessionId
        """
    )
    suspend fun finishSession(
        sessionId: String,
        durationSeconds: Long,
        userBodyWeightKg: Float?,
        updatedAtMillis: Long
    )

    @Query("DELETE FROM training_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: String)
}
