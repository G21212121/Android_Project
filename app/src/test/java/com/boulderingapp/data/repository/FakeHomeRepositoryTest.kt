package com.boulderingapp.data.repository

import com.boulderingapp.domain.model.ClimbGrade
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class FakeHomeRepositoryTest {

    @Test
    fun `getCalendarData returns streak and sample grades for current and mockup months`() = runBlocking {
        val repository = FakeHomeRepository()
        val data = repository.getCalendarData().first()

        assertEquals(21, data.weeksStreak)
        assertEquals(ClimbGrade.G5C, data.workoutGradesByDate[LocalDate.of(2025, 9, 3)])
        assertEquals(ClimbGrade.G5A, data.workoutGradesByDate[LocalDate.of(2025, 9, 5)])
        assertEquals(ClimbGrade.G6A_PLUS, data.workoutGradesByDate[LocalDate.of(2025, 9, 9)])
        assertEquals(ClimbGrade.G5C_PLUS, data.workoutGradesByDate[LocalDate.of(2025, 9, 12)])

        val currentMonth = YearMonth.now()
        assertEquals(ClimbGrade.G6A_PLUS, data.workoutGradesByDate[currentMonth.atDay(9)])
    }
}
