package com.boulderingapp.data.local

import com.boulderingapp.data.local.converter.BoulderingTypeConverters
import com.boulderingapp.data.local.entity.BoulderRouteWithDetails
import com.boulderingapp.data.local.entity.ExerciseWithSeries
import com.boulderingapp.data.local.entity.HangboardExerciseWithSeries
import com.boulderingapp.data.local.entity.TrainingPlanWithDetails
import com.boulderingapp.data.local.entity.TrainingSectionType
import com.boulderingapp.data.local.entity.TrainingSectionWithDetails
import com.boulderingapp.data.local.entity.TrainingSessionWithDetails
import com.boulderingapp.data.local.entity.UserEntity
import com.boulderingapp.data.local.mapper.toDomain
import com.boulderingapp.data.local.mapper.toEntitiesBundle
import com.boulderingapp.data.local.mapper.toEntity
import com.boulderingapp.data.local.mapper.toUserProfile
import com.boulderingapp.data.local.security.PasswordHasher
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.BoulderTag
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseMetricType
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.HangboardFinger
import com.boulderingapp.domain.model.HangboardGripType
import com.boulderingapp.domain.model.HangboardHand
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.PredefinedBoulderTag
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoulderingDatabaseUnitTest {

    @Test
    fun `password hasher produces unique salted hashes and verifies correctly`() {
        val first = PasswordHasher.hashPassword("SecretPass123!")
        val second = PasswordHasher.hashPassword("SecretPass123!")

        assertNotEquals(first.saltBase64, second.saltBase64)
        assertNotEquals(first.hashBase64, second.hashBase64)
        assertTrue(PasswordHasher.verifyPassword("SecretPass123!", first.hashBase64, first.saltBase64))
        assertFalse(PasswordHasher.verifyPassword("WrongPass123!", first.hashBase64, first.saltBase64))
        assertFalse(PasswordHasher.verifyPassword("SecretPass123!", "bad!", first.saltBase64))
        assertFalse(PasswordHasher.verifyPassword("SecretPass123!", first.hashBase64, "bad!"))
    }

    @Test
    fun `type converters round trip enums and finger sets`() {
        val converters = BoulderingTypeConverters()

        assertEquals(ClimbGrade.G6B_PLUS, converters.toClimbGrade(converters.fromClimbGrade(ClimbGrade.G6B_PLUS)))
        assertEquals(ClimbGrade.UNKNOWN, converters.toClimbGrade("NO_SUCH_GRADE"))
        assertEquals(SendType.FLASH, converters.toSendType(converters.fromSendType(SendType.FLASH)))
        assertEquals(MediaType.VIDEO, converters.toMediaType(converters.fromMediaType(MediaType.VIDEO)))
        assertEquals(ExerciseMetricType.TIME, converters.toExerciseMetricType(converters.fromExerciseMetricType(ExerciseMetricType.TIME)))
        assertEquals(HangboardHand.LEFT, converters.toHangboardHand(converters.fromHangboardHand(HangboardHand.LEFT)))
        assertEquals(HangboardGripType.HALF_CRIMP, converters.toHangboardGripType(converters.fromHangboardGripType(HangboardGripType.HALF_CRIMP)))
        assertEquals(TrainingSectionType.HANGBOARD, converters.toTrainingSectionType(converters.fromTrainingSectionType(TrainingSectionType.HANGBOARD)))

        val fingers = setOf(HangboardFinger.INDEX, HangboardFinger.RING, HangboardFinger.PINKY)
        assertEquals(fingers, converters.toHangboardFingers(converters.fromHangboardFingers(fingers)))
        assertEquals(emptySet<HangboardFinger>(), converters.toHangboardFingers(""))
    }

    @Test
    fun `training session and user map cleanly to entities and back preserving order`() {
        val userEntity = UserEntity(
            id = "user-1",
            email = "climber@example.com",
            username = "Ola",
            passwordHash = "hash",
            passwordSalt = "salt",
            avatarUri = "content://avatars/ola.png",
            bodyWeightKg = 62.5f,
            isDarkTheme = false,
            animationFps = 60,
            createdAtMillis = 100L,
            updatedAtMillis = 200L
        )
        val profile = userEntity.toUserProfile()
        assertEquals("Ola", profile.username)
        assertEquals("content://avatars/ola.png", profile.avatarUrl)
        assertEquals(62.5f, profile.bodyWeightKg)

        val session = TrainingSession(
            id = "session-1",
            planId = "plan-1",
            title = "Evening Boulder",
            startedAtMillis = 1_000L,
            durationSeconds = 3_600L,
            isFinished = true,
            userBodyWeightKg = 62.5f,
            sections = listOf(
                TrainingSection.BoulderingSection(
                    id = "sec-b",
                    title = "BOULDERING",
                    note = "Good skin",
                    isNotePinned = true,
                    routes = listOf(
                        BoulderRoute(
                            id = "route-1",
                            grade = ClimbGrade.G6A_PLUS,
                            sendType = SendType.FLASH,
                            attempts = 1,
                            tags = listOf(
                                PredefinedBoulderTag.CRIMPS.toBoulderTag(),
                                BoulderTag.Custom("heel hook"),
                                BoulderTag.Custom("heel hook")
                            ),
                            note = "Static start",
                            media = listOf(
                                TrainingMedia(id = "media-1", uri = "file:///photo.jpg", type = MediaType.IMAGE)
                            ),
                            loggedAtSeconds = 420L
                        )
                    )
                ),
                TrainingSection.ExerciseSection(
                    id = "sec-e",
                    title = "WEIGHTLIFTING",
                    exercises = listOf(
                        Exercise(
                            id = "ex-1",
                            name = "Weighted Pull-ups",
                            metricType = ExerciseMetricType.REPS,
                            usesBodyWeight = true,
                            note = "Full ROM",
                            isNotePinned = true,
                            series = listOf(
                                ExerciseSeries(id = "ser-1", seriesCount = 4, reps = 5, durationSeconds = 0, weightKg = 15f),
                                ExerciseSeries(id = "ser-2", seriesCount = 1, reps = 8, durationSeconds = 0, weightKg = null)
                            )
                        )
                    )
                ),
                TrainingSection.HangboardSection(
                    id = "sec-h",
                    title = "HANGBOARD",
                    exercises = listOf(
                        HangboardExercise(
                            id = "hb-1",
                            name = "Max hangs",
                            hand = HangboardHand.BOTH,
                            gripType = HangboardGripType.HALF_CRIMP,
                            fingers = HangboardFinger.DEFAULT_FOUR,
                            edgeWidthMm = 20,
                            slopeAngleDeg = 0,
                            metricType = ExerciseMetricType.TIME,
                            series = listOf(
                                ExerciseSeries(id = "ser-h1", seriesCount = 5, reps = 1, durationSeconds = 10, weightKg = 10f)
                            )
                        )
                    )
                )
            )
        )

        val sessionEntity = session.toEntity(userId = "user-1", updatedAtMillis = 5_000L)
        val bundle = session.sections.toEntitiesBundle(sessionId = session.id)

        // Deduplicated duplicate custom tag
        assertEquals(2, bundle.tags.size)

        // Reconstruct relation with reversed lists to verify orderIndex sorting
        val relation = TrainingSessionWithDetails(
            session = sessionEntity,
            sections = bundle.sections.reversed().map { sec ->
                TrainingSectionWithDetails(
                    section = sec,
                    routes = bundle.routes.filter { it.sectionId == sec.id }.reversed().map { route ->
                        BoulderRouteWithDetails(
                            route = route,
                            tags = bundle.tags.filter { it.routeId == route.id }.reversed(),
                            media = bundle.media.filter { it.routeId == route.id }.reversed()
                        )
                    },
                    exercises = bundle.exercises.filter { it.sectionId == sec.id }.reversed().map { ex ->
                        ExerciseWithSeries(
                            exercise = ex,
                            series = bundle.series.filter { it.exerciseId == ex.id }.reversed()
                        )
                    },
                    hangboardExercises = bundle.hangboardExercises.filter { it.sectionId == sec.id }.reversed().map { hb ->
                        HangboardExerciseWithSeries(
                            exercise = hb,
                            series = bundle.series.filter { it.hangboardExerciseId == hb.id }.reversed()
                        )
                    }
                )
            }
        )

        val restored = relation.toDomain()
        assertEquals(session.id, restored.id)
        assertEquals(62.5f, restored.userBodyWeightKg)
        assertEquals(listOf("sec-b", "sec-e", "sec-h"), restored.sections.map { it.id })

        val boulderSection = restored.sections[0] as TrainingSection.BoulderingSection
        assertEquals(2, boulderSection.routes[0].tags.size)
        assertEquals("crimps", boulderSection.routes[0].tags[0].label)
        assertEquals("heel hook", boulderSection.routes[0].tags[1].label)

        val exerciseSection = restored.sections[1] as TrainingSection.ExerciseSection
        assertTrue(exerciseSection.exercises[0].usesBodyWeight)
        assertEquals(listOf("ser-1", "ser-2"), exerciseSection.exercises[0].series.map { it.id })

        val hangboardSection = restored.sections[2] as TrainingSection.HangboardSection
        assertEquals(HangboardGripType.HALF_CRIMP, hangboardSection.exercises[0].gripType)
    }

    @Test
    fun `training plan maps cleanly to entity bundle and back`() {
        val plan = TrainingPlan(
            id = "plan-1",
            name = "Plan A",
            sections = listOf(
                TrainingSection.BoulderingSection(id = "p-sec-1", title = "BOULDERING")
            ),
            createdAtMillis = 10L,
            updatedAtMillis = 20L
        )
        val planEntity = plan.toEntity(userId = "user-1")
        val bundle = plan.sections.toEntitiesBundle(planId = plan.id)

        val restored = TrainingPlanWithDetails(
            plan = planEntity,
            sections = bundle.sections.map { sec ->
                TrainingSectionWithDetails(
                    section = sec,
                    routes = emptyList(),
                    exercises = emptyList(),
                    hangboardExercises = emptyList()
                )
            }
        ).toDomain()

        assertEquals(plan, restored)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `toEntitiesBundle requires exactly one owner id`() {
        emptyList<TrainingSection>().toEntitiesBundle(sessionId = "s1", planId = "p1")
    }
}
