package com.boulderingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.boulderingapp.data.local.entity.TrainingPlanEntity
import com.boulderingapp.data.local.entity.TrainingPlanWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingPlanDao {

    @Upsert
    suspend fun upsertPlan(plan: TrainingPlanEntity)

    @Transaction
    @Query("SELECT * FROM training_plans WHERE userId = :userId ORDER BY updatedAtMillis DESC")
    fun observePlansForUser(userId: String): Flow<List<TrainingPlanWithDetails>>

    @Transaction
    @Query("SELECT * FROM training_plans WHERE id = :planId LIMIT 1")
    suspend fun getPlanById(planId: String): TrainingPlanWithDetails?

    @Query("SELECT EXISTS(SELECT 1 FROM training_plans WHERE id = :planId)")
    suspend fun planExists(planId: String): Boolean

    @Query("DELETE FROM training_plans WHERE id = :planId")
    suspend fun deletePlanById(planId: String)
}
