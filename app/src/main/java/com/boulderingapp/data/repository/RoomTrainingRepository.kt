package com.boulderingapp.data.repository

import android.content.Context
import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.mapper.toDomain
import com.boulderingapp.data.local.session.LocalUserSessionManager
import com.boulderingapp.data.local.storage.LocalMediaStorage
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class RoomTrainingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: BoulderingDatabase,
    private val sessionManager: LocalUserSessionManager
) : TrainingRepository {

    private val sessionDao get() = database.trainingSessionDao()
    private val planDao get() = database.trainingPlanDao()
    private val contentDao get() = database.trainingContentDao()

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
        val previousUris = sessionDao.getSessionById(session.id)?.toDomain()?.mediaUris().orEmpty()
        val updated = session.copy(isFinished = false)
        database.saveSessionWithDetails(
            userId = userId,
            session = updated
        )
        cleanupOrphanedMedia(previousUris - updated.mediaUris())
    }

    override suspend fun updateFinishedSession(session: TrainingSession) {
        val userId = sessionManager.getActiveUserId() ?: return
        val previousUris = sessionDao.getSessionById(session.id)?.toDomain()?.mediaUris().orEmpty()
        val updated = session.copy(isFinished = true)
        database.saveSessionWithDetails(
            userId = userId,
            session = updated
        )
        cleanupOrphanedMedia(previousUris - updated.mediaUris())
    }

    override suspend fun getPlanById(planId: String): TrainingPlan? {
        val userId = sessionManager.getActiveUserId() ?: return null
        val relation = planDao.getPlanById(planId) ?: return null
        return if (relation.plan.userId == userId) relation.toDomain() else null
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
        val activeRelation = sessionDao.observeActiveSessionForUser(userId).first() ?: return
        val previousUris = activeRelation.toDomain().mediaUris()
        sessionDao.deleteSessionById(activeRelation.session.id)
        cleanupOrphanedMedia(previousUris)
    }

    override suspend fun deleteSession(sessionId: String) {
        val previousUris = sessionDao.getSessionById(sessionId)?.toDomain()?.mediaUris().orEmpty()
        sessionDao.deleteSessionById(sessionId)
        cleanupOrphanedMedia(previousUris)
    }

    private suspend fun cleanupOrphanedMedia(candidateUris: Set<String>) {
        if (candidateUris.isEmpty()) return
        withContext(Dispatchers.IO) {
            candidateUris.forEach { uri ->
                if (!contentDao.mediaUriExists(uri)) {
                    LocalMediaStorage.deleteRouteMediaIfManaged(context, uri)
                }
            }
        }
    }
}

private fun TrainingSession.mediaUris(): Set<String> =
    sections
        .filterIsInstance<TrainingSection.BoulderingSection>()
        .flatMap { it.routes }
        .flatMap { it.media }
        .map { it.uri }
        .toSet()
