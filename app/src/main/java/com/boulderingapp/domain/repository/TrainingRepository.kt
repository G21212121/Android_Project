package com.boulderingapp.domain.repository

import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSession
import kotlinx.coroutines.flow.Flow

interface TrainingRepository {
    fun getActiveSession(): Flow<TrainingSession?>
    fun getFinishedSessions(): Flow<List<TrainingSession>>
    fun getPlans(): Flow<List<TrainingPlan>>
    suspend fun getSessionById(sessionId: String): TrainingSession?
    suspend fun startSession(session: TrainingSession)
    suspend fun updateActiveSession(session: TrainingSession)
    suspend fun updateFinishedSession(session: TrainingSession)
    suspend fun getPlanById(planId: String): TrainingPlan?
    suspend fun savePlan(plan: TrainingPlan)
    suspend fun deletePlan(planId: String)
    suspend fun finishActiveSession(durationSeconds: Long, userBodyWeightKg: Float? = null)
    suspend fun discardActiveSession()
    suspend fun deleteSession(sessionId: String)
}
