package com.boulderingapp.data.local.converter

import androidx.room.TypeConverter
import com.boulderingapp.data.local.entity.TrainingSectionType
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.SendType
import java.time.DayOfWeek

class BoulderingTypeConverters {

    @TypeConverter
    fun fromTrainingSectionType(value: TrainingSectionType): String = value.name

    @TypeConverter
    fun toTrainingSectionType(value: String): TrainingSectionType =
        TrainingSectionType.entries.firstOrNull { it.name == value } ?: TrainingSectionType.EXERCISE

    @TypeConverter
    fun fromClimbGrade(value: ClimbGrade): String = value.name

    @TypeConverter
    fun toClimbGrade(value: String): ClimbGrade =
        ClimbGrade.entries.firstOrNull { it.name == value } ?: ClimbGrade.UNKNOWN

    @TypeConverter
    fun fromSendType(value: SendType): String = value.name

    @TypeConverter
    fun toSendType(value: String): SendType =
        SendType.entries.firstOrNull { it.name == value } ?: SendType.ATTEMPT

    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun toMediaType(value: String): MediaType =
        MediaType.entries.firstOrNull { it.name == value } ?: MediaType.IMAGE

    @TypeConverter
    fun fromExerciseMetricType(value: ExerciseMetricType): String = value.name

    @TypeConverter
    fun toExerciseMetricType(value: String): ExerciseMetricType =
        ExerciseMetricType.entries.firstOrNull { it.name == value } ?: ExerciseMetricType.REPS

    @TypeConverter
    fun fromHangboardHand(value: HangboardHand): String = value.name

    @TypeConverter
    fun toHangboardHand(value: String): HangboardHand =
        HangboardHand.entries.firstOrNull { it.name == value } ?: HangboardHand.BOTH

    @TypeConverter
    fun fromHangboardGripType(value: HangboardGripType): String = value.name

    @TypeConverter
    fun toHangboardGripType(value: String): HangboardGripType =
        HangboardGripType.entries.firstOrNull { it.name == value } ?: HangboardGripType.OPEN_HAND

    @TypeConverter
    fun fromHangboardFingers(value: Set<HangboardFinger>): String =
        HangboardFinger.entries
            .filter { it in value }
            .joinToString(separator = ",") { it.name }

    @TypeConverter
    fun toHangboardFingers(value: String): Set<HangboardFinger> {
        if (value.isBlank()) return emptySet()
        return value.split(",")
            .mapNotNull { token ->
                val trimmed = token.trim()
                HangboardFinger.entries.firstOrNull { it.name == trimmed }
            }
            .toSet()
    }

    @TypeConverter
    fun fromDayOfWeekSet(value: Set<DayOfWeek>): String =
        DayOfWeek.entries
            .filter { it in value }
            .joinToString(separator = ",") { it.name }

    @TypeConverter
    fun toDayOfWeekSet(value: String): Set<DayOfWeek> {
        if (value.isBlank()) return emptySet()
        return value.split(",")
            .mapNotNull { token ->
                val trimmed = token.trim()
                DayOfWeek.entries.firstOrNull { it.name == trimmed }
            }
            .toSet()
    }
}
