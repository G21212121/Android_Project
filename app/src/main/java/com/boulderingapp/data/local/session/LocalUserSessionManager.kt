package com.boulderingapp.data.local.session

import androidx.room.withTransaction
import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.entity.BodyWeightEntryEntity
import com.boulderingapp.data.local.entity.LocalSessionEntity
import com.boulderingapp.data.local.entity.UserEntity
import com.boulderingapp.data.local.security.PasswordHasher
import com.boulderingapp.data.repository.FakeProfileRepository
import com.boulderingapp.data.repository.FakeTrainingRepository
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Zarządza aktualnie zalogowanym użytkownikiem w SQLite (`local_session`)
 * oraz jednorazowym wypełnieniem pustej bazy danymi startowymi (pierwsze uruchomienie).
 */
@Singleton
class LocalUserSessionManager @Inject constructor(
    private val database: BoulderingDatabase
) {
    private val initMutex = Mutex()

    @Volatile
    private var initialized = false

    fun observeActiveUserId(): Flow<String?> =
        database.userDao()
            .observeLocalSession()
            .map { it?.activeUserId }
            .distinctUntilChanged()

    suspend fun getActiveUserId(): String? {
        ensureInitialized()
        return database.userDao().getLocalSession()?.activeUserId
    }

    suspend fun setActiveUser(userId: String?) {
        database.userDao().upsertLocalSession(
            LocalSessionEntity(
                id = LocalSessionEntity.SINGLETON_ID,
                activeUserId = userId,
                authToken = null,
                refreshToken = null,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun ensureInitialized() {
        if (initialized) return
        withContext(Dispatchers.IO) {
            initMutex.withLock {
                if (initialized) return@withLock
                seedIfDatabaseIsEmpty()
                initialized = true
            }
        }
    }

    private suspend fun seedIfDatabaseIsEmpty() {
        val userDao = database.userDao()
        database.withTransaction {
            val existingSession = userDao.getLocalSession()
            val userCount = userDao.getUserCount()
            if (existingSession != null || userCount > 0) {
                return@withTransaction
            }

            val now = System.currentTimeMillis()
            val sampleProfile = FakeProfileRepository.createInitialUserProfile()
            val hashedPassword = PasswordHasher.hashPassword(DEFAULT_DEMO_PASSWORD)

            userDao.insertUser(
                UserEntity(
                    id = DEFAULT_USER_ID,
                    email = DEFAULT_USER_EMAIL,
                    username = sampleProfile.username,
                    passwordHash = hashedPassword.hashBase64,
                    passwordSalt = hashedPassword.saltBase64,
                    avatarUri = sampleProfile.avatarUrl,
                    bodyWeightKg = sampleProfile.bodyWeightKg,
                    isDarkTheme = true,
                    animationFps = 60,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )

            val zoneId = ZoneId.systemDefault()
            val sampleBodyWeightHistory = FakeProfileRepository.createSampleBodyWeightHistory()
            if (sampleBodyWeightHistory.isNotEmpty()) {
                sampleBodyWeightHistory.forEach { entry ->
                    val recordedAtMillis = entry.date
                        .atStartOfDay(zoneId)
                        .toInstant()
                        .toEpochMilli()
                    userDao.upsertBodyWeightEntry(
                        BodyWeightEntryEntity(
                            id = UUID.randomUUID().toString(),
                            userId = DEFAULT_USER_ID,
                            weightKg = entry.weightKg,
                            recordedAtMillis = recordedAtMillis
                        )
                    )
                }
            } else {
                sampleProfile.bodyWeightKg?.let { bw ->
                    userDao.upsertBodyWeightEntry(
                        BodyWeightEntryEntity(
                            id = UUID.randomUUID().toString(),
                            userId = DEFAULT_USER_ID,
                            weightKg = bw,
                            recordedAtMillis = now
                        )
                    )
                }
            }

            userDao.upsertLocalSession(
                LocalSessionEntity(
                    id = LocalSessionEntity.SINGLETON_ID,
                    activeUserId = DEFAULT_USER_ID,
                    authToken = null,
                    refreshToken = null,
                    updatedAtMillis = now
                )
            )

            val initialActiveSession = FakeTrainingRepository.createInitialActiveSession()
            val finishedSessions = FakeTrainingRepository.createSampleFinishedSessions()
            val initialPlans = buildSeedPlans(
                activeSession = initialActiveSession,
                finishedSessions = finishedSessions,
                nowMillis = now
            )

            initialPlans.forEach { plan ->
                database.savePlanWithDetails(userId = DEFAULT_USER_ID, plan = plan)
            }
            database.saveSessionWithDetails(
                userId = DEFAULT_USER_ID,
                session = initialActiveSession,
                updatedAtMillis = now
            )
            finishedSessions.forEach { finished ->
                database.saveSessionWithDetails(
                    userId = DEFAULT_USER_ID,
                    session = finished,
                    updatedAtMillis = finished.startedAtMillis
                )
            }
        }
    }

    companion object {
        const val DEFAULT_USER_ID = "local-user-default"
        const val DEFAULT_USER_EMAIL = "climber@bouldering.local"
        private const val DEFAULT_DEMO_PASSWORD = "DemoPass123"

        /**
         * Buduje listę planów startowych tak, aby każda seedowana sesja z niepustym `planId`
         * miała odpowiadający rekord rodzica w tabeli `training_plans`.
         */
        internal fun buildSeedPlans(
            activeSession: TrainingSession,
            finishedSessions: List<TrainingSession>,
            nowMillis: Long
        ): List<TrainingPlan> {
            val plansById = linkedMapOf<String, TrainingPlan>()

            val planAId = activeSession.planId
            if (!planAId.isNullOrBlank()) {
                plansById[planAId] = TrainingPlan.fromSession(
                    session = activeSession,
                    id = planAId,
                    name = activeSession.title,
                    createdAtMillis = nowMillis,
                    updatedAtMillis = nowMillis
                )
            }

            finishedSessions.forEach { session ->
                val planId = session.planId
                if (!planId.isNullOrBlank() && planId !in plansById) {
                    plansById[planId] = TrainingPlan.fromSession(
                        session = session,
                        id = planId,
                        name = session.title,
                        createdAtMillis = session.startedAtMillis,
                        updatedAtMillis = session.startedAtMillis
                    )
                }
            }

            return plansById.values.toList()
        }
    }
}
