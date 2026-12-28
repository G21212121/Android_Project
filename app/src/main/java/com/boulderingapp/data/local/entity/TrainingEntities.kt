package com.boulderingapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import java.time.DayOfWeek

enum class TrainingSectionType {
    EXERCISE,
    BOULDERING,
    HANGBOARD
}

@Entity(
    tableName = "training_plans",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"])
    ]
)
data class TrainingPlanEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val scheduledDays: Set<DayOfWeek> = emptySet(),
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "training_sessions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TrainingPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["planId"]),
        Index(value = ["startedAtMillis"]),
        Index(value = ["isFinished"])
    ]
)
data class TrainingSessionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val planId: String? = null,
    val title: String,
    val startedAtMillis: Long,
    val durationSeconds: Long,
    val isFinished: Boolean,
    val userBodyWeightKg: Float? = null,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "training_sections",
    foreignKeys = [
        ForeignKey(
            entity = TrainingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TrainingPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId"]),
        Index(value = ["planId"])
    ]
)
data class TrainingSectionEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String? = null,
    val planId: String? = null,
    val type: TrainingSectionType,
    val title: String,
    val note: String? = null,
    val isNotePinned: Boolean = false,
    val orderIndex: Int
)

@Entity(
    tableName = "boulder_routes",
    foreignKeys = [
        ForeignKey(
            entity = TrainingSectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sectionId"]),
        Index(value = ["grade"])
    ]
)
data class BoulderRouteEntity(
    @PrimaryKey
    val id: String,
    val sectionId: String,
    val orderIndex: Int,
    val grade: ClimbGrade,
    val sendType: SendType,
    val attempts: Int,
    val note: String? = null,
    val loggedAtSeconds: Long
)

@Entity(
    tableName = "route_tags",
    primaryKeys = ["routeId", "storageKey"],
    foreignKeys = [
        ForeignKey(
            entity = BoulderRouteEntity::class,
            parentColumns = ["id"],
            childColumns = ["routeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["routeId"]),
        Index(value = ["storageKey"])
    ]
)
data class RouteTagEntity(
    val routeId: String,
    val storageKey: String,
    val orderIndex: Int
)

@Entity(
    tableName = "route_media",
    foreignKeys = [
        ForeignKey(
            entity = BoulderRouteEntity::class,
            parentColumns = ["id"],
            childColumns = ["routeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["routeId"])
    ]
)
data class RouteMediaEntity(
    @PrimaryKey
    val id: String,
    val routeId: String,
    val uri: String,
    val type: MediaType,
    val orderIndex: Int
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = TrainingSectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sectionId"])
    ]
)
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val sectionId: String,
    val orderIndex: Int,
    val name: String,
    val metricType: ExerciseMetricType,
    val usesBodyWeight: Boolean = false,
    val note: String? = null,
    val isNotePinned: Boolean = false
)

@Entity(
    tableName = "hangboard_exercises",
    foreignKeys = [
        ForeignKey(
            entity = TrainingSectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sectionId"])
    ]
)
data class HangboardExerciseEntity(
    @PrimaryKey
    val id: String,
    val sectionId: String,
    val orderIndex: Int,
    val name: String,
    val hand: HangboardHand,
    val gripType: HangboardGripType,
    val fingers: Set<HangboardFinger>,
    val edgeWidthMm: Int? = null,
    val slopeAngleDeg: Int = 0,
    val metricType: ExerciseMetricType,
    val note: String? = null,
    val isNotePinned: Boolean = false
)

@Entity(
    tableName = "exercise_series",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = HangboardExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["hangboardExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["exerciseId"]),
        Index(value = ["hangboardExerciseId"])
    ]
)
data class ExerciseSeriesEntity(
    @PrimaryKey
    val id: String,
    val exerciseId: String? = null,
    val hangboardExerciseId: String? = null,
    val orderIndex: Int,
    val seriesCount: Int,
    val reps: Int,
    val durationSeconds: Int,
    val weightKg: Float? = null,
    val isCompleted: Boolean = false
)
