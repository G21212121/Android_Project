package com.boulderingapp.data.local.mapper

import com.boulderingapp.data.local.entity.BoulderRouteEntity
import com.boulderingapp.data.local.entity.BoulderRouteWithDetails
import com.boulderingapp.data.local.entity.ExerciseEntity
import com.boulderingapp.data.local.entity.ExerciseSeriesEntity
import com.boulderingapp.data.local.entity.ExerciseWithSeries
import com.boulderingapp.data.local.entity.HangboardExerciseEntity
import com.boulderingapp.data.local.entity.HangboardExerciseWithSeries
import com.boulderingapp.data.local.entity.RouteMediaEntity
import com.boulderingapp.data.local.entity.RouteTagEntity
import com.boulderingapp.data.local.entity.TrainingPlanEntity
import com.boulderingapp.data.local.entity.TrainingPlanWithDetails
import com.boulderingapp.data.local.entity.TrainingSectionEntity
import com.boulderingapp.data.local.entity.TrainingSectionType
import com.boulderingapp.data.local.entity.TrainingSectionWithDetails
import com.boulderingapp.data.local.entity.TrainingSessionEntity
import com.boulderingapp.data.local.entity.TrainingSessionWithDetails
import com.boulderingapp.data.local.entity.UserEntity
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import com.boulderingapp.domain.model.UserProfile

data class TrainingSectionsBundle(
    val sections: List<TrainingSectionEntity>,
    val routes: List<BoulderRouteEntity>,
    val tags: List<RouteTagEntity>,
    val media: List<RouteMediaEntity>,
    val exercises: List<ExerciseEntity>,
    val hangboardExercises: List<HangboardExerciseEntity>,
    val series: List<ExerciseSeriesEntity>
)

fun UserEntity.toUserProfile(): UserProfile = UserProfile(
    username = username,
    email = email,
    avatarUrl = avatarUri,
    bodyWeightKg = bodyWeightKg,
    isDarkTheme = isDarkTheme,
    animationFps = animationFps
)

fun TrainingSession.toEntity(
    userId: String,
    updatedAtMillis: Long = System.currentTimeMillis()
): TrainingSessionEntity = TrainingSessionEntity(
    id = id,
    userId = userId,
    planId = planId,
    title = title,
    startedAtMillis = startedAtMillis,
    durationSeconds = durationSeconds,
    isFinished = isFinished,
    userBodyWeightKg = userBodyWeightKg,
    updatedAtMillis = updatedAtMillis
)

fun TrainingPlan.toEntity(
    userId: String
): TrainingPlanEntity = TrainingPlanEntity(
    id = id,
    userId = userId,
    name = name,
    scheduledDays = scheduledDays,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun List<TrainingSection>.toEntitiesBundle(
    sessionId: String? = null,
    planId: String? = null
): TrainingSectionsBundle {
    require((sessionId != null) xor (planId != null)) {
        "Exactly one of sessionId or planId must be set"
    }

    val sectionEntities = mutableListOf<TrainingSectionEntity>()
    val routeEntities = mutableListOf<BoulderRouteEntity>()
    val tagEntities = mutableListOf<RouteTagEntity>()
    val mediaEntities = mutableListOf<RouteMediaEntity>()
    val exerciseEntities = mutableListOf<ExerciseEntity>()
    val hangboardEntities = mutableListOf<HangboardExerciseEntity>()
    val seriesEntities = mutableListOf<ExerciseSeriesEntity>()

    forEachIndexed { sectionIndex, section ->
        val type = when (section) {
            is TrainingSection.ExerciseSection -> TrainingSectionType.EXERCISE
            is TrainingSection.BoulderingSection -> TrainingSectionType.BOULDERING
            is TrainingSection.HangboardSection -> TrainingSectionType.HANGBOARD
        }
        sectionEntities += TrainingSectionEntity(
            id = section.id,
            sessionId = sessionId,
            planId = planId,
            type = type,
            title = section.title,
            note = section.note,
            isNotePinned = section.isNotePinned,
            orderIndex = sectionIndex
        )

        when (section) {
            is TrainingSection.BoulderingSection -> {
                section.routes.forEachIndexed { routeIndex, route ->
                    routeEntities += BoulderRouteEntity(
                        id = route.id,
                        sectionId = section.id,
                        orderIndex = routeIndex,
                        grade = route.grade,
                        sendType = route.sendType,
                        attempts = route.attempts,
                        note = route.note,
                        loggedAtSeconds = route.loggedAtSeconds
                    )
                    route.tags
                        .distinctBy { it.storageKey }
                        .forEachIndexed { tagIndex, tag ->
                            tagEntities += RouteTagEntity(
                                routeId = route.id,
                                storageKey = tag.storageKey,
                                orderIndex = tagIndex
                            )
                        }
                    route.media.forEachIndexed { mediaIndex, item ->
                        mediaEntities += RouteMediaEntity(
                            id = item.id,
                            routeId = route.id,
                            uri = item.uri,
                            type = item.type,
                            orderIndex = mediaIndex
                        )
                    }
                }
            }

            is TrainingSection.ExerciseSection -> {
                section.exercises.forEachIndexed { exerciseIndex, exercise ->
                    exerciseEntities += ExerciseEntity(
                        id = exercise.id,
                        sectionId = section.id,
                        orderIndex = exerciseIndex,
                        name = exercise.name,
                        metricType = exercise.metricType,
                        usesBodyWeight = exercise.usesBodyWeight,
                        note = exercise.note,
                        isNotePinned = exercise.isNotePinned
                    )
                    exercise.series.forEachIndexed { seriesIndex, item ->
                        seriesEntities += ExerciseSeriesEntity(
                            id = item.id,
                            exerciseId = exercise.id,
                            hangboardExerciseId = null,
                            orderIndex = seriesIndex,
                            seriesCount = item.seriesCount,
                            reps = item.reps,
                            durationSeconds = item.durationSeconds,
                            weightKg = item.weightKg,
                            isCompleted = item.isCompleted
                        )
                    }
                }
            }

            is TrainingSection.HangboardSection -> {
                section.exercises.forEachIndexed { exerciseIndex, hang ->
                    hangboardEntities += HangboardExerciseEntity(
                        id = hang.id,
                        sectionId = section.id,
                        orderIndex = exerciseIndex,
                        name = hang.name,
                        hand = hang.hand,
                        gripType = hang.gripType,
                        fingers = hang.fingers,
                        edgeWidthMm = hang.edgeWidthMm,
                        slopeAngleDeg = hang.slopeAngleDeg,
                        metricType = hang.metricType,
                        note = hang.note,
                        isNotePinned = hang.isNotePinned
                    )
                    hang.series.forEachIndexed { seriesIndex, item ->
                        seriesEntities += ExerciseSeriesEntity(
                            id = item.id,
                            exerciseId = null,
                            hangboardExerciseId = hang.id,
                            orderIndex = seriesIndex,
                            seriesCount = item.seriesCount,
                            reps = item.reps,
                            durationSeconds = item.durationSeconds,
                            weightKg = item.weightKg,
                            isCompleted = item.isCompleted
                        )
                    }
                }
            }
        }
    }

    return TrainingSectionsBundle(
        sections = sectionEntities,
        routes = routeEntities,
        tags = tagEntities,
        media = mediaEntities,
        exercises = exerciseEntities,
        hangboardExercises = hangboardEntities,
        series = seriesEntities
    )
}

fun TrainingSessionWithDetails.toDomain(): TrainingSession = TrainingSession(
    id = session.id,
    planId = session.planId,
    title = session.title,
    startedAtMillis = session.startedAtMillis,
    durationSeconds = session.durationSeconds,
    isFinished = session.isFinished,
    userBodyWeightKg = session.userBodyWeightKg,
    sections = sections.sortedBy { it.section.orderIndex }.map { it.toDomain() }
)

fun TrainingPlanWithDetails.toDomain(): TrainingPlan = TrainingPlan(
    id = plan.id,
    name = plan.name,
    sections = sections.sortedBy { it.section.orderIndex }.map { it.toDomain() },
    scheduledDays = plan.scheduledDays,
    createdAtMillis = plan.createdAtMillis,
    updatedAtMillis = plan.updatedAtMillis
)

fun TrainingSectionWithDetails.toDomain(): TrainingSection = when (section.type) {
    TrainingSectionType.BOULDERING -> TrainingSection.BoulderingSection(
        id = section.id,
        title = section.title,
        note = section.note,
        isNotePinned = section.isNotePinned,
        routes = routes.sortedBy { it.route.orderIndex }.map { it.toDomain() }
    )

    TrainingSectionType.EXERCISE -> TrainingSection.ExerciseSection(
        id = section.id,
        title = section.title,
        note = section.note,
        isNotePinned = section.isNotePinned,
        exercises = exercises.sortedBy { it.exercise.orderIndex }.map { it.toDomain() }
    )

    TrainingSectionType.HANGBOARD -> TrainingSection.HangboardSection(
        id = section.id,
        title = section.title,
        note = section.note,
        isNotePinned = section.isNotePinned,
        exercises = hangboardExercises.sortedBy { it.exercise.orderIndex }.map { it.toDomain() }
    )
}

private fun BoulderRouteWithDetails.toDomain(): BoulderRoute = BoulderRoute(
    id = route.id,
    grade = route.grade,
    sendType = route.sendType,
    attempts = route.attempts,
    tags = tags
        .sortedBy { it.orderIndex }
        .mapNotNull { BoulderTag.fromStorageKey(it.storageKey) },
    note = route.note,
    media = media
        .sortedBy { it.orderIndex }
        .map { TrainingMedia(id = it.id, uri = it.uri, type = it.type) },
    loggedAtSeconds = route.loggedAtSeconds
)

private fun ExerciseWithSeries.toDomain(): Exercise = Exercise(
    id = exercise.id,
    name = exercise.name,
    metricType = exercise.metricType,
    usesBodyWeight = exercise.usesBodyWeight,
    note = exercise.note,
    isNotePinned = exercise.isNotePinned,
    series = series.sortedBy { it.orderIndex }.map { it.toDomain() }
)

private fun HangboardExerciseWithSeries.toDomain(): HangboardExercise = HangboardExercise(
    id = exercise.id,
    name = exercise.name,
    hand = exercise.hand,
    gripType = exercise.gripType,
    fingers = exercise.fingers,
    edgeWidthMm = exercise.edgeWidthMm,
    slopeAngleDeg = exercise.slopeAngleDeg,
    metricType = exercise.metricType,
    note = exercise.note,
    isNotePinned = exercise.isNotePinned,
    series = series.sortedBy { it.orderIndex }.map { it.toDomain() }
)

private fun ExerciseSeriesEntity.toDomain(): ExerciseSeries = ExerciseSeries(
    id = id,
    seriesCount = seriesCount,
    reps = reps,
    durationSeconds = durationSeconds,
    weightKg = weightKg,
    isCompleted = isCompleted
)
