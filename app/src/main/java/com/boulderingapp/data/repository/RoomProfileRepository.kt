package com.boulderingapp.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.entity.BodyWeightEntryEntity
import com.boulderingapp.data.local.mapper.toDomain
import com.boulderingapp.data.local.mapper.toUserProfile
import com.boulderingapp.data.local.session.LocalUserSessionManager
import com.boulderingapp.data.local.storage.LocalMediaStorage
import com.boulderingapp.domain.model.BodyWeightEntry
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.ProfileStats
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.UserProfile
import com.boulderingapp.domain.model.isWarmUp
import com.boulderingapp.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val ONE_DAY_MILLIS = 24L * 60 * 60 * 1000
private val PYRAMID_GRADES: List<ClimbGrade> = ClimbGrade.entries.filter { it != ClimbGrade.UNKNOWN }

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class RoomProfileRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: BoulderingDatabase,
    private val sessionManager: LocalUserSessionManager
) : ProfileRepository {

    private val userDao get() = database.userDao()
    private val sessionDao get() = database.trainingSessionDao()

    private fun observeActiveUserId(): Flow<String?> = flow {
        sessionManager.ensureInitialized()
        emitAll(sessionManager.observeActiveUserId())
    }

    override fun getUserProfile(): Flow<UserProfile> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(UserProfile(username = ""))
            } else {
                userDao.observeUserById(userId).map { entity ->
                    entity?.toUserProfile() ?: UserProfile(username = "")
                }
            }
        }

    override fun getProfileStats(period: TimePeriod): Flow<ProfileStats> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(computeProfileStats(emptyList(), period))
            } else {
                sessionDao.observeFinishedSessionsForUser(userId).map { sessions ->
                    computeProfileStats(
                        finishedSessions = sessions.map { it.toDomain() },
                        period = period
                    )
                }
            }
        }

    override fun getBodyWeightHistory(): Flow<List<BodyWeightEntry>> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(emptyList())
            } else {
                userDao.observeBodyWeightHistory(userId).map { entries ->
                    entries.toBodyWeightHistory()
                }
            }
        }

    override suspend fun updateUsername(username: String) {
        val trimmed = username.trim()
        if (trimmed.isEmpty()) return
        val userId = sessionManager.getActiveUserId() ?: return
        userDao.updateUsername(
            userId = userId,
            username = trimmed,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun updateEmail(email: String) {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return
        val userId = sessionManager.getActiveUserId() ?: return
        userDao.updateEmail(
            userId = userId,
            email = trimmed,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun updateBodyWeight(bodyWeightKg: Float?) {
        val userId = sessionManager.getActiveUserId() ?: return
        val now = System.currentTimeMillis()
        val zoneId = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(now).atZone(zoneId).toLocalDate()
        val dayStartMillis = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEndMillis = today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        database.withTransaction {
            userDao.updateBodyWeight(
                userId = userId,
                bodyWeightKg = bodyWeightKg,
                updatedAtMillis = now
            )
            if (bodyWeightKg != null) {
                userDao.deleteBodyWeightEntriesInRange(
                    userId = userId,
                    startMillis = dayStartMillis,
                    endMillis = dayEndMillis
                )
                userDao.upsertBodyWeightEntry(
                    BodyWeightEntryEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        weightKg = bodyWeightKg,
                        recordedAtMillis = now
                    )
                )
            }
        }
    }

    override suspend fun updateAvatar(avatarUrl: String) {
        val userId = sessionManager.getActiveUserId() ?: return
        val previousAvatar = userDao.getUserById(userId)?.avatarUri
        userDao.updateAvatarUri(
            userId = userId,
            avatarUri = avatarUrl,
            updatedAtMillis = System.currentTimeMillis()
        )
        if (previousAvatar != null && previousAvatar != avatarUrl) {
            withContext(Dispatchers.IO) {
                LocalMediaStorage.deleteAvatarIfManaged(context, previousAvatar)
            }
        }
    }

    override suspend fun resetAvatar() {
        val userId = sessionManager.getActiveUserId() ?: return
        val previousAvatar = userDao.getUserById(userId)?.avatarUri
        userDao.updateAvatarUri(
            userId = userId,
            avatarUri = null,
            updatedAtMillis = System.currentTimeMillis()
        )
        if (previousAvatar != null) {
            withContext(Dispatchers.IO) {
                LocalMediaStorage.deleteAvatarIfManaged(context, previousAvatar)
            }
        }
    }

    override suspend fun updateDarkTheme(isDarkTheme: Boolean) {
        val userId = sessionManager.getActiveUserId() ?: return
        userDao.updateDarkTheme(
            userId = userId,
            isDarkTheme = isDarkTheme,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun updateAnimationFps(animationFps: Int?) {
        val userId = sessionManager.getActiveUserId() ?: return
        userDao.updateAnimationFps(
            userId = userId,
            animationFps = animationFps,
            updatedAtMillis = System.currentTimeMillis()
        )
    }
}

internal fun computeProfileStats(
    finishedSessions: List<TrainingSession>,
    period: TimePeriod,
    nowMillis: Long = System.currentTimeMillis()
): ProfileStats {
    val cutoffMillis = when (period) {
        TimePeriod.TOTAL -> Long.MIN_VALUE
        TimePeriod.LAST_WEEK -> nowMillis - 7L * ONE_DAY_MILLIS
        TimePeriod.LAST_MONTH -> nowMillis - 30L * ONE_DAY_MILLIS
        TimePeriod.LAST_YEAR -> nowMillis - 365L * ONE_DAY_MILLIS
    }

    val completedRoutes = finishedSessions
        .filter { it.isFinished && it.startedAtMillis >= cutoffMillis }
        .flatMap { it.sections }
        .filterNot { it.isWarmUp }
        .filterIsInstance<TrainingSection.BoulderingSection>()
        .flatMap { it.routes }
        .filter { it.sendType == SendType.TOP || it.sendType == SendType.FLASH }

    val countsByGrade = mutableMapOf<ClimbGrade, Int>()
    completedRoutes.forEach { route ->
        if (route.grade != ClimbGrade.UNKNOWN) {
            countsByGrade[route.grade] = (countsByGrade[route.grade] ?: 0) + 1
        }
    }

    val pyramid = PYRAMID_GRADES.map { grade ->
        GradePyramidItem(grade = grade, count = countsByGrade[grade] ?: 0)
    }
    val highestGrade = completedRoutes
        .filter { it.grade != ClimbGrade.UNKNOWN }
        .maxByOrNull { it.grade.ordinal }
        ?.grade

    return ProfileStats(
        period = period,
        highestGrade = highestGrade,
        topCount = completedRoutes.size,
        flashCount = completedRoutes.count { it.sendType == SendType.FLASH },
        gradePyramid = pyramid
    )
}

internal fun List<BodyWeightEntryEntity>.toBodyWeightHistory(
    zoneId: ZoneId = ZoneId.systemDefault()
): List<BodyWeightEntry> =
    groupBy { entry ->
        Instant.ofEpochMilli(entry.recordedAtMillis).atZone(zoneId).toLocalDate()
    }
        .map { (date, dayEntries) ->
            val latest = dayEntries.maxBy { it.recordedAtMillis }
            BodyWeightEntry(date = date, weightKg = latest.weightKg)
        }
        .sortedBy { it.date }
