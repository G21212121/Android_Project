package com.boulderingapp.data.repository

import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.mapper.toDomain
import com.boulderingapp.data.local.session.LocalUserSessionManager
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.HomeCalendarData
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.isWarmUp
import com.boulderingapp.domain.repository.HomeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class RoomHomeRepository @Inject constructor(
    private val database: BoulderingDatabase,
    private val sessionManager: LocalUserSessionManager
) : HomeRepository {

    private fun observeActiveUserId(): Flow<String?> = flow {
        sessionManager.ensureInitialized()
        emitAll(sessionManager.observeActiveUserId())
    }

    override fun getCalendarData(): Flow<HomeCalendarData> =
        observeActiveUserId().flatMapLatest { userId ->
            if (userId == null) {
                flowOf(HomeCalendarData())
            } else {
                database.trainingSessionDao().observeFinishedSessionsForUser(userId).map { list ->
                    computeHomeCalendarData(
                        finishedSessions = list.map { it.toDomain() }
                    )
                }
            }
        }
}

internal fun computeHomeCalendarData(
    finishedSessions: List<TrainingSession>,
    today: LocalDate = LocalDate.now(),
    zoneId: ZoneId = ZoneId.systemDefault()
): HomeCalendarData {
    val bestGradeByDate = mutableMapOf<LocalDate, ClimbGrade>()
    val workoutWeeks = mutableSetOf<LocalDate>()

    finishedSessions
        .filter { it.isFinished }
        .forEach { session ->
            val date = Instant.ofEpochMilli(session.startedAtMillis).atZone(zoneId).toLocalDate()
            workoutWeeks += date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

            val bestGrade = session.sections
                .filterNot { it.isWarmUp }
                .filterIsInstance<TrainingSection.BoulderingSection>()
                .flatMap { it.routes }
                .filter {
                    (it.sendType == SendType.TOP || it.sendType == SendType.FLASH) &&
                        it.grade != ClimbGrade.UNKNOWN
                }
                .maxByOrNull { it.grade.ordinal }
                ?.grade

            if (bestGrade != null) {
                val previousBest = bestGradeByDate[date]
                if (previousBest == null || bestGrade.ordinal > previousBest.ordinal) {
                    bestGradeByDate[date] = bestGrade
                }
            }
        }

    val currentWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val previousWeek = currentWeek.minusWeeks(1)
    var cursor = when {
        currentWeek in workoutWeeks -> currentWeek
        previousWeek in workoutWeeks -> previousWeek
        else -> null
    }
    var streak = 0
    while (cursor != null && cursor in workoutWeeks) {
        streak += 1
        cursor = cursor.minusWeeks(1)
    }

    return HomeCalendarData(
        weeksStreak = streak,
        workoutGradesByDate = bestGradeByDate
    )
}
