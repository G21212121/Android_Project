package com.boulderingapp.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class BoulderRouteWithDetails(
    @Embedded val route: BoulderRouteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "routeId"
    )
    val tags: List<RouteTagEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "routeId"
    )
    val media: List<RouteMediaEntity>
)

data class ExerciseWithSeries(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "exerciseId"
    )
    val series: List<ExerciseSeriesEntity>
)

data class HangboardExerciseWithSeries(
    @Embedded val exercise: HangboardExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "hangboardExerciseId"
    )
    val series: List<ExerciseSeriesEntity>
)

data class TrainingSectionWithDetails(
    @Embedded val section: TrainingSectionEntity,
    @Relation(
        entity = BoulderRouteEntity::class,
        parentColumn = "id",
        entityColumn = "sectionId"
    )
    val routes: List<BoulderRouteWithDetails>,
    @Relation(
        entity = ExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sectionId"
    )
    val exercises: List<ExerciseWithSeries>,
    @Relation(
        entity = HangboardExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sectionId"
    )
    val hangboardExercises: List<HangboardExerciseWithSeries>
)

data class TrainingSessionWithDetails(
    @Embedded val session: TrainingSessionEntity,
    @Relation(
        entity = TrainingSectionEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val sections: List<TrainingSectionWithDetails>
)

data class TrainingPlanWithDetails(
    @Embedded val plan: TrainingPlanEntity,
    @Relation(
        entity = TrainingSectionEntity::class,
        parentColumn = "id",
        entityColumn = "planId"
    )
    val sections: List<TrainingSectionWithDetails>
)
