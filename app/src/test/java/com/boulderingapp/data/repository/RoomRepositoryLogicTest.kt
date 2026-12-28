package com.boulderingapp.data.repository

import com.boulderingapp.data.local.entity.BodyWeightEntryEntity
import com.boulderingapp.data.local.session.LocalUserSessionManager
import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.Exercise
import com.boulderingapp.domain.model.ExerciseSeries
import com.boulderingapp.domain.model.HangboardExercise
import com.boulderingapp.domain.model.SendType
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.domain.model.TrainingPlan
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset

class RoomRepositoryLogicTest {

    private val zoneUtc = ZoneOffset.UTC

    private fun epochMillis(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(zoneUtc).toInstant().toEpochMilli()

    @Test
    fun `computeProfileStats aggregates periods ignoring warm up and attempts`() {
        val now = epochMillis(2026, 12, 27)
        val sessions = listOf(
            TrainingSession(
                id = "s-recent",
                startedAtMillis = epochMillis(2026, 12, 24), // 3 days ago
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        title = "WARM UP",
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G8A, sendType = SendType.FLASH)
                        )
                    ),
                    TrainingSection.BoulderingSection(
                        title = "BOULDERING",
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G5C, sendType = SendType.FLASH),
                            BoulderRoute(grade = ClimbGrade.G6A_PLUS, sendType = SendType.TOP),
                            BoulderRoute(grade = ClimbGrade.G7A, sendType = SendType.ATTEMPT),
                            BoulderRoute(grade = ClimbGrade.UNKNOWN, sendType = SendType.TOP)
                        )
                    )
                )
            ),
            TrainingSession(
                id = "s-month",
                startedAtMillis = epochMillis(2026, 12, 5), // 22 days ago
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        title = "BOULDERING",
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G6B, sendType = SendType.TOP)
                        )
                    )
                )
            ),
            TrainingSession(
                id = "s-old",
                startedAtMillis = epochMillis(2025, 1, 10), // > 1 year ago
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        title = "BOULDERING",
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G6C, sendType = SendType.FLASH)
                        )
                    )
                )
            ),
            TrainingSession(
                id = "s-active",
                startedAtMillis = epochMillis(2026, 12, 27),
                isFinished = false,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        title = "BOULDERING",
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G8C, sendType = SendType.FLASH)
                        )
                    )
                )
            )
        )

        val lastWeek = computeProfileStats(sessions, TimePeriod.LAST_WEEK, nowMillis = now)
        assertEquals(3, lastWeek.topCount) // 5C, 6A+, UNKNOWN TOP
        assertEquals(1, lastWeek.flashCount)
        assertEquals(ClimbGrade.G6A_PLUS, lastWeek.highestGrade)
        assertEquals(ClimbGrade.entries.filter { it != ClimbGrade.UNKNOWN }, lastWeek.gradePyramid.map { it.grade })
        assertFalse(lastWeek.gradePyramid.any { it.grade == ClimbGrade.UNKNOWN })

        val lastMonth = computeProfileStats(sessions, TimePeriod.LAST_MONTH, nowMillis = now)
        assertEquals(4, lastMonth.topCount)
        assertEquals(1, lastMonth.flashCount)
        assertEquals(ClimbGrade.G6B, lastMonth.highestGrade)

        val total = computeProfileStats(sessions, TimePeriod.TOTAL, nowMillis = now)
        assertEquals(5, total.topCount)
        assertEquals(2, total.flashCount)
        assertEquals(ClimbGrade.G6C, total.highestGrade)
    }

    @Test
    fun `computeHomeCalendarData picks highest grade per day and computes weeks streak`() {
        val today = LocalDate.of(2026, 12, 27) // Sunday
        val sessions = listOf(
            // Same week as today (Mon Dec 21 - Sun Dec 27) — two sessions on Dec 24
            TrainingSession(
                id = "s1",
                startedAtMillis = epochMillis(2026, 12, 24),
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G5B, sendType = SendType.TOP),
                            BoulderRoute(grade = ClimbGrade.G7A, sendType = SendType.ATTEMPT)
                        )
                    )
                )
            ),
            TrainingSession(
                id = "s2",
                startedAtMillis = epochMillis(2026, 12, 24),
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G6A_PLUS, sendType = SendType.FLASH)
                        )
                    )
                )
            ),
            // Previous week (Mon Dec 14 - Sun Dec 20)
            TrainingSession(
                id = "s3",
                startedAtMillis = epochMillis(2026, 12, 16),
                isFinished = true,
                sections = listOf(
                    TrainingSection.ExerciseSection(title = "WEIGHTLIFTING")
                )
            ),
            // Two weeks ago (Mon Dec 7 - Sun Dec 13)
            TrainingSession(
                id = "s4",
                startedAtMillis = epochMillis(2026, 12, 9),
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G5C, sendType = SendType.TOP)
                        )
                    )
                )
            ),
            // Gap week missed (Nov 30 - Dec 6), older session Nov 25
            TrainingSession(
                id = "s5",
                startedAtMillis = epochMillis(2026, 11, 25),
                isFinished = true,
                sections = listOf(
                    TrainingSection.BoulderingSection(
                        routes = listOf(
                            BoulderRoute(grade = ClimbGrade.G6B, sendType = SendType.FLASH)
                        )
                    )
                )
            )
        )

        val calendar = computeHomeCalendarData(sessions, today = today, zoneId = zoneUtc)
        assertEquals(3, calendar.weeksStreak)
        assertEquals(ClimbGrade.G6A_PLUS, calendar.workoutGradesByDate[LocalDate.of(2026, 12, 24)])
        assertNull(calendar.workoutGradesByDate[LocalDate.of(2026, 12, 16)])
        assertEquals(ClimbGrade.G5C, calendar.workoutGradesByDate[LocalDate.of(2026, 12, 9)])

        // On Monday morning of the next week (Dec 28), streak should remain 3 until week ends
        val nextMonday = LocalDate.of(2026, 12, 28)
        val mondayCalendar = computeHomeCalendarData(sessions, today = nextMonday, zoneId = zoneUtc)
        assertEquals(3, mondayCalendar.weeksStreak)

        // Two weeks later with no new workout, streak resets to 0
        val afterGap = LocalDate.of(2027, 1, 6)
        val brokenCalendar = computeHomeCalendarData(sessions, today = afterGap, zoneId = zoneUtc)
        assertEquals(0, brokenCalendar.weeksStreak)
    }

    @Test
    fun `training plan created from session generates distinct primary keys`() {
        val session = TrainingSession(
            id = "session-1",
            title = "Plan A",
            sections = listOf(
                TrainingSection.ExerciseSection(
                    id = "sec-ex",
                    title = "WEIGHTLIFTING",
                    exercises = listOf(
                        Exercise(
                            id = "ex-1",
                            name = "Pull-ups",
                            series = listOf(ExerciseSeries(id = "ser-1", isCompleted = true))
                        )
                    )
                ),
                TrainingSection.BoulderingSection(
                    id = "sec-b",
                    title = "BOULDERING",
                    routes = listOf(BoulderRoute(id = "route-1"))
                ),
                TrainingSection.HangboardSection(
                    id = "sec-hb",
                    title = "HANGBOARD",
                    exercises = listOf(
                        HangboardExercise(
                            id = "hb-1",
                            name = "Max hangs",
                            series = listOf(ExerciseSeries(id = "ser-hb-1", isCompleted = true))
                        )
                    )
                )
            )
        )

        val plan = TrainingPlan.fromSession(
            session = session,
            id = "plan-1",
            scheduledDays = setOf(DayOfWeek.TUESDAY)
        )
        assertEquals(setOf(DayOfWeek.TUESDAY), plan.scheduledDays)

        val planExSection = plan.sections[0] as TrainingSection.ExerciseSection
        assertNotEquals("sec-ex", planExSection.id)
        assertNotEquals("ex-1", planExSection.exercises[0].id)
        assertNotEquals("ser-1", planExSection.exercises[0].series[0].id)
        assertFalse(planExSection.exercises[0].series[0].isCompleted)

        val planBoulderSection = plan.sections[1] as TrainingSection.BoulderingSection
        assertNotEquals("sec-b", planBoulderSection.id)
        assertEquals(0, planBoulderSection.routes.size)

        val planHangSection = plan.sections[2] as TrainingSection.HangboardSection
        assertNotEquals("sec-hb", planHangSection.id)
        assertNotEquals("hb-1", planHangSection.exercises[0].id)
        assertNotEquals("ser-hb-1", planHangSection.exercises[0].series[0].id)
        assertFalse(planHangSection.exercises[0].series[0].isCompleted)
    }

    @Test
    fun `toBodyWeightHistory keeps latest entry per day sorted ascending`() {
        val dec20Morning = epochMillis(2026, 12, 20) + 8 * 3600_000L
        val dec20Evening = epochMillis(2026, 12, 20) + 20 * 3600_000L
        val dec18 = epochMillis(2026, 12, 18) + 9 * 3600_000L

        val mapped = listOf(
            BodyWeightEntryEntity("1", "u1", 70.5f, dec20Morning),
            BodyWeightEntryEntity("2", "u1", 69.8f, dec20Evening),
            BodyWeightEntryEntity("3", "u1", 71.2f, dec18)
        ).toBodyWeightHistory(zoneId = zoneUtc)

        assertEquals(2, mapped.size)
        assertEquals(LocalDate.of(2026, 12, 18), mapped[0].date)
        assertEquals(71.2f, mapped[0].weightKg)
        assertEquals(LocalDate.of(2026, 12, 20), mapped[1].date)
        assertEquals(69.8f, mapped[1].weightKg)
    }

    @Test
    fun `seed plans cover all referenced session planIds without primary key collisions`() {
        val activeSession = FakeTrainingRepository.createInitialActiveSession()
        val finishedSessions = FakeTrainingRepository.createSampleFinishedSessions()
        val plans = LocalUserSessionManager.buildSeedPlans(
            activeSession = activeSession,
            finishedSessions = finishedSessions,
            nowMillis = 1_000L
        )

        val planIds = plans.map { it.id }.toSet()
        val allSessions = listOf(activeSession) + finishedSessions
        allSessions.forEach { session ->
            val fkPlanId = session.planId
            if (fkPlanId != null) {
                assertEquals("Missing seeded parent planId=$fkPlanId", true, fkPlanId in planIds)
            }
        }

        val allSections = plans.flatMap { it.sections } + allSessions.flatMap { it.sections }
        assertEquals(allSections.size, allSections.map { it.id }.toSet().size)

        val allExerciseIds = allSections
            .filterIsInstance<TrainingSection.ExerciseSection>()
            .flatMap { it.exercises }
            .map { it.id }
        assertEquals(allExerciseIds.size, allExerciseIds.toSet().size)

        val allHangIds = allSections
            .filterIsInstance<TrainingSection.HangboardSection>()
            .flatMap { it.exercises }
            .map { it.id }
        assertEquals(allHangIds.size, allHangIds.toSet().size)

        val allSeriesIds = allSections.flatMap { section ->
            when (section) {
                is TrainingSection.ExerciseSection -> section.exercises.flatMap { ex -> ex.series.map { it.id } }
                is TrainingSection.HangboardSection -> section.exercises.flatMap { hb -> hb.series.map { it.id } }
                is TrainingSection.BoulderingSection -> emptyList()
            }
        }
        assertEquals(allSeriesIds.size, allSeriesIds.toSet().size)
    }
}
