package com.boulderingapp.data.repository

import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.PredefinedBoulderTag
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.repository.TrainingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tymczasowa implementacja [TrainingRepository] działająca w pamięci RAM.
 * Zostanie później podmieniona na implementację z Room / zdalnym backendem bez zmian w ViewModelach i UI.
 */
@Singleton
class FakeTrainingRepository @Inject constructor() : TrainingRepository {
    private val _activeSession = MutableStateFlow<TrainingSession?>(createInitialActiveSession())
    private val _finishedSessions = MutableStateFlow(createSampleFinishedSessions())
    private val _plans = MutableStateFlow<List<TrainingPlan>>(emptyList())

    override fun getActiveSession(): Flow<TrainingSession?> = _activeSession.asStateFlow()

    override fun getFinishedSessions(): Flow<List<TrainingSession>> = _finishedSessions.asStateFlow()

    override fun getPlans(): Flow<List<TrainingPlan>> = _plans.asStateFlow()

    override suspend fun getSessionById(sessionId: String): TrainingSession? {
        val active = _activeSession.value
        if (active?.id == sessionId) return active
        return _finishedSessions.value.firstOrNull { it.id == sessionId }
    }

    override suspend fun startSession(session: TrainingSession) {
        _activeSession.value = session.copy(isFinished = false)
    }

    override suspend fun updateActiveSession(session: TrainingSession) {
        _activeSession.value = session
    }

    override suspend fun updateFinishedSession(session: TrainingSession) {
        _finishedSessions.update { sessions ->
            sessions.map { existing ->
                if (existing.id == session.id) {
                    session.copy(isFinished = true)
                } else {
                    existing
                }
            }
        }
    }

    override suspend fun getPlanById(planId: String): TrainingPlan? =
        _plans.value.firstOrNull { it.id == planId }

    override suspend fun savePlan(plan: TrainingPlan) {
        val now = System.currentTimeMillis()
        _plans.update { existing ->
            val index = existing.indexOfFirst { it.id == plan.id }
            if (index >= 0) {
                val original = existing[index]
                val updated = plan.copy(
                    createdAtMillis = original.createdAtMillis,
                    updatedAtMillis = now
                )
                existing.toMutableList().apply { set(index, updated) }
            } else {
                val created = plan.copy(
                    createdAtMillis = plan.createdAtMillis,
                    updatedAtMillis = plan.updatedAtMillis
                )
                existing + created
            }
        }
    }

    override suspend fun deletePlan(planId: String) {
        _plans.update { existing ->
            existing.filterNot { it.id == planId }
        }
    }

    override suspend fun finishActiveSession(durationSeconds: Long, userBodyWeightKg: Float?) {
        val current = _activeSession.value ?: return
        val finished = current.copy(
            durationSeconds = durationSeconds,
            userBodyWeightKg = userBodyWeightKg ?: current.userBodyWeightKg,
            isFinished = true
        )
        _finishedSessions.update { listOf(finished) + it }
        _activeSession.value = null
    }

    override suspend fun discardActiveSession() {
        _activeSession.value = null
    }

    override suspend fun deleteSession(sessionId: String) {
        _finishedSessions.update { sessions ->
            sessions.filterNot { it.id == sessionId }
        }
    }

    companion object {
        private const val ONE_DAY_MILLIS = 24L * 60 * 60 * 1000
        // 1h 08m 59s w milisekundach – odpowiada czasowi na makiecie ekranu
        private const val MOCK_ELAPSED_MILLIS = ((1 * 3600) + (8 * 60) + 59) * 1000L

        /**
         * Sesja startowa odwzorowująca makietę Current Training Screen ("Plan A").
         */
        fun createInitialActiveSession(): TrainingSession = TrainingSession(
            id = "session-active-plan-a",
            planId = "plan-a",
            title = "Plan A",
            startedAtMillis = System.currentTimeMillis() - MOCK_ELAPSED_MILLIS,
            durationSeconds = 0L,
            isFinished = false,
            sections = listOf(
                TrainingSection.ExerciseSection(
                    id = "section-warmup",
                    title = "WARM UP",
                    exercises = listOf(
                        Exercise(
                            id = "exercise-1",
                            name = "Exercise nr. 1",
                            note = null,
                            series = listOf(
                                ExerciseSeries(
                                    id = "series-1-1",
                                    seriesCount = 1,
                                    reps = 15,
                                    weightKg = 15f
                                ),
                                ExerciseSeries(
                                    id = "series-1-2",
                                    seriesCount = 1,
                                    reps = 15,
                                    weightKg = 20f
                                )
                            )
                        ),
                        Exercise(
                            id = "exercise-2",
                            name = "Exercise nr. 2",
                            note = "Text example",
                            isNotePinned = true,
                            series = listOf(
                                ExerciseSeries(
                                    id = "series-2-1",
                                    seriesCount = 1,
                                    reps = 12,
                                    weightKg = null // BW
                                )
                            )
                        )
                    )
                ),
                TrainingSection.BoulderingSection(
                    id = "section-bouldering",
                    title = "BOULDERING SECTION",
                    routes = listOf(
                        BoulderRoute(
                            id = "route-1",
                            grade = ClimbGrade.G5C_PLUS,
                            sendType = SendType.FLASH,
                            attempts = 1,
                            tags = listOf(
                                PredefinedBoulderTag.OVERHANG.toBoulderTag(),
                                PredefinedBoulderTag.DYNO.toBoulderTag()
                            ),
                            loggedAtSeconds = 12 * 60L // 12 min
                        ),
                        BoulderRoute(
                            id = "route-2",
                            grade = ClimbGrade.G6A,
                            sendType = SendType.TOP,
                            attempts = 2,
                            tags = listOf(PredefinedBoulderTag.SLAB.toBoulderTag()),
                            loggedAtSeconds = 28 * 60L // 28 min
                        ),
                        BoulderRoute(
                            id = "route-3",
                            grade = ClimbGrade.G6B_PLUS,
                            sendType = SendType.ATTEMPT,
                            attempts = 5,
                            tags = listOf(
                                PredefinedBoulderTag.CRIMPS.toBoulderTag(),
                                PredefinedBoulderTag.POWERFUL.toBoulderTag(),
                                PredefinedBoulderTag.TECHNICAL.toBoulderTag(),
                                BoulderTag.Custom("heel hook")
                            ),
                            media = listOf(
                                TrainingMedia(
                                    id = "media-1",
                                    uri = "sample_image_1",
                                    type = MediaType.IMAGE
                                ),
                                TrainingMedia(
                                    id = "media-2",
                                    uri = "sample_video_1",
                                    type = MediaType.VIDEO
                                ),
                                TrainingMedia(
                                    id = "media-3",
                                    uri = "sample_image_2",
                                    type = MediaType.IMAGE
                                ),
                                TrainingMedia(
                                    id = "media-4",
                                    uri = "sample_image_3",
                                    type = MediaType.IMAGE
                                )
                            ),
                            loggedAtSeconds = 51 * 60L // 51 min
                        ),
                        BoulderRoute(
                            id = "route-4",
                            grade = ClimbGrade.G6B,
                            sendType = SendType.TOP,
                            attempts = 3,
                            tags = listOf(
                                PredefinedBoulderTag.SLAB.toBoulderTag(),
                                PredefinedBoulderTag.TECHNICAL.toBoulderTag()
                            ),
                            note = "Text example",
                            loggedAtSeconds = 68 * 60L // 1:08 h
                        )
                    )
                )
            )
        )

        fun createSamplePlans(): List<TrainingPlan> = listOf(
            TrainingPlan.fromSession(
                session = createInitialActiveSession(),
                id = "plan-a",
                name = "Plan A"
            )
        )

        /**
         * Przykładowe zakończone sesje pod przyszły Previous Trainings Screen oraz statystyki profilu.
         */
        fun createSampleFinishedSessions(): List<TrainingSession> {
            val now = System.currentTimeMillis()
            return listOf(
                TrainingSession(
                    id = "session-past-1",
                    planId = "plan-a",
                    title = "Plan A",
                    startedAtMillis = now - 3 * ONE_DAY_MILLIS,
                    durationSeconds = 5400L, // 1h 30m
                    isFinished = true,
                    sections = listOf(
                        TrainingSection.ExerciseSection(
                            id = "past-1-warmup",
                            title = "WARM UP",
                            exercises = listOf(
                                Exercise(
                                    id = "past-1-ex-1",
                                    name = "Pull-ups",
                                    series = listOf(
                                        ExerciseSeries(seriesCount = 3, reps = 8, weightKg = null)
                                    )
                                )
                            )
                        ),
                        TrainingSection.BoulderingSection(
                            id = "past-1-bouldering",
                            title = "BOULDERING SECTION",
                            routes = listOf(
                                BoulderRoute(
                                    grade = ClimbGrade.G5B,
                                    sendType = SendType.FLASH,
                                    attempts = 1,
                                    tags = listOf(PredefinedBoulderTag.SLAB.toBoulderTag())
                                ),
                                BoulderRoute(
                                    grade = ClimbGrade.G6A,
                                    sendType = SendType.FLASH,
                                    attempts = 1,
                                    tags = listOf(PredefinedBoulderTag.CRIMPS.toBoulderTag())
                                ),
                                BoulderRoute(
                                    grade = ClimbGrade.G6A_PLUS,
                                    sendType = SendType.TOP,
                                    attempts = 4,
                                    tags = listOf(
                                        PredefinedBoulderTag.OVERHANG.toBoulderTag(),
                                        PredefinedBoulderTag.POWERFUL.toBoulderTag()
                                    )
                                )
                            )
                        )
                    )
                ),
                TrainingSession(
                    id = "session-past-2",
                    planId = "plan-b",
                    title = "Plan B – Power Endurance",
                    startedAtMillis = now - 7 * ONE_DAY_MILLIS,
                    durationSeconds = 4800L, // 1h 20m
                    isFinished = true,
                    sections = listOf(
                        TrainingSection.BoulderingSection(
                            id = "past-2-bouldering",
                            title = "BOULDERING SECTION",
                            routes = listOf(
                                BoulderRoute(
                                    grade = ClimbGrade.G5C,
                                    sendType = SendType.FLASH,
                                    attempts = 1,
                                    tags = listOf(PredefinedBoulderTag.TECHNICAL.toBoulderTag())
                                ),
                                BoulderRoute(
                                    grade = ClimbGrade.G6B,
                                    sendType = SendType.ATTEMPT,
                                    attempts = 6,
                                    tags = listOf(
                                        PredefinedBoulderTag.OVERHANG.toBoulderTag(),
                                        PredefinedBoulderTag.DYNO.toBoulderTag()
                                    ),
                                    note = "Almost stuck the top hold"
                                )
                            )
                        )
                    )
                ),
                TrainingSession(
                    id = "session-past-3",
                    planId = null,
                    title = "Strength & Hangboard",
                    startedAtMillis = now - 35 * ONE_DAY_MILLIS,
                    durationSeconds = 3300L, // 55m
                    isFinished = true,
                    userBodyWeightKg = 70f,
                    sections = listOf(
                        TrainingSection.ExerciseSection(
                            id = "past-3-weights",
                            title = "WEIGHTLIFTING",
                            exercises = listOf(
                                Exercise(
                                    id = "past-3-ex-1",
                                    name = "Weighted Pull-ups",
                                    metricType = ExerciseMetricType.REPS,
                                    usesBodyWeight = true,
                                    series = listOf(
                                        ExerciseSeries(seriesCount = 4, reps = 5, weightKg = 15f)
                                    )
                                ),
                                Exercise(
                                    id = "past-3-ex-2",
                                    name = "Dumbbell Rows",
                                    metricType = ExerciseMetricType.REPS,
                                    series = listOf(
                                        ExerciseSeries(seriesCount = 3, reps = 10, weightKg = 20f)
                                    )
                                )
                            )
                        ),
                        TrainingSection.HangboardSection(
                            id = "past-3-hangboard",
                            title = "HANGBOARD",
                            exercises = listOf(
                                HangboardExercise(
                                    id = "past-3-hb-1",
                                    name = "Max Hangs 20mm",
                                    gripType = HangboardGripType.HALF_CRIMP,
                                    fingers = HangboardFinger.DEFAULT_FOUR,
                                    edgeWidthMm = 20,
                                    slopeAngleDeg = 0,
                                    metricType = ExerciseMetricType.TIME,
                                    note = "3 min rest between sets",
                                    series = listOf(
                                        ExerciseSeries(seriesCount = 5, durationSeconds = 10, weightKg = 10f)
                                    )
                                )
                            )
                        )
                    )
                )
            )
        }
    }
}
