package com.boulderingapp.data.repository

import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.mapper.toDomain
import com.boulderingapp.data.local.session.LocalUserSessionManager
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class RoomTrainingRepository @Inject constructor(
    private val database: BoulderingDatabase,
    private val sessionManager: LocalUserSessionManager
) : TrainingRepository {

    private val sessionDao get() = database.trainingSessionDao()
    private val planDao get() = database.trainingPlanDao()

    private fun observeActiveUserId(): Flow<String?> = flow {
        sessionManager.ensureInitialized()
        emitAll(sessionManager.observeActiveUserId())
    }

    override fun getActiveSession(): Flow<TrainingSession?> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(null)
            } else {
                sessionDao.observeActiveSessionForUser(userId).map { it?.toDomain() }
            }
        }

    override fun getFinishedSessions(): Flow<List<TrainingSession>> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(emptyList())
            } else {
                sessionDao.observeFinishedSessionsForUser(userId).map { list ->
                    list.map { it.toDomain() }
                }
            }
        }

    override fun getPlans(): Flow<List<TrainingPlan>> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(emptyList())
            } else {
                planDao.observePlansForUser(userId).map { list ->
                    list.map { it.toDomain() }
                }
            }
        }

    override suspend fun getSessionById(sessionId: String): TrainingSession? {
        val userId = sessionManager.getActiveUserId() ?: return null
        val relation = sessionDao.getSessionById(sessionId) ?: return null
        return if (relation.session.userId == userId) relation.toDomain() else null
    }

    override suspend fun startSession(session: TrainingSession) {
        val userId = sessionManager.getActiveUserId() ?: return
        database.saveSessionWithDetails(
            userId = userId,
            session = session.copy(isFinished = false)
        )
    }

    override suspend fun updateActiveSession(session: TrainingSession) {
        val userId = sessionManager.getActiveUserId() ?: return
        database.saveSessionWithDetails(
            userId = userId,
            session = session.copy(isFinished = false)
        )
    }

    override suspend fun updateFinishedSession(session: TrainingSession) {
        val userId = sessionManager.getActiveUserId() ?: return
        database.saveSessionWithDetails(
            userId = userId,
            session = session.copy(isFinished = true)
        )
    }

    override suspend fun savePlan(plan: TrainingPlan) {
        val userId = sessionManager.getActiveUserId() ?: return
        val existing = planDao.getPlanById(plan.id)?.plan
        val now = System.currentTimeMillis()
        val normalized = if (existing != null) {
            plan.copy(
                createdAtMillis = existing.createdAtMillis,
                updatedAtMillis = now
            )
        } else {
            plan
        }
        database.savePlanWithDetails(userId = userId, plan = normalized)
    }

    override suspend fun deletePlan(planId: String) {
        planDao.deletePlanById(planId)
    }

    override suspend fun finishActiveSession(durationSeconds: Long, userBodyWeightKg: Float?) {
        val userId = sessionManager.getActiveUserId() ?: return
        val activeSession = sessionDao.observeActiveSessionForUser(userId).first()?.session ?: return
        sessionDao.finishSession(
            sessionId = activeSession.id,
            durationSeconds = durationSeconds,
            userBodyWeightKg = userBodyWeightKg,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun discardActiveSession() {
        val userId = sessionManager.getActiveUserId() ?: return
        val activeSession = sessionDao.observeActiveSessionForUser(userId).first()?.session ?: return
        sessionDao.deleteSessionById(activeSession.id)
    }

    override suspend fun deleteSession(sessionId: String) {
        sessionDao.deleteSessionById(sessionId)
    }
}
