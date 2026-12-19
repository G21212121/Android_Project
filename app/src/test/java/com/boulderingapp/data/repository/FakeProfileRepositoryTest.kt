package com.boulderingapp.data.repository

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.TimePeriod
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class FakeProfileRepositoryTest {

    @Test
    fun `getProfileStats covers full grade range from G1 to G9A without UNKNOWN`() = runBlocking {
        val repository = FakeProfileRepository()
        val stats = repository.getProfileStats(TimePeriod.TOTAL).first()
        val grades = stats.gradePyramid.map { it.grade }

        assertEquals(ClimbGrade.entries.filter { it != ClimbGrade.UNKNOWN }, grades)
        assertFalse(grades.contains(ClimbGrade.UNKNOWN))
        assertEquals(ClimbGrade.G1, grades.first())
        assertEquals(ClimbGrade.G9A, grades.last())
    }

    @Test
    fun `getProfileStats preserves sample counts and highest grade for each period`() = runBlocking {
        val repository = FakeProfileRepository()

        val total = repository.getProfileStats(TimePeriod.TOTAL).first()
        val totalCounts = total.gradePyramid.associate { it.grade to it.count }
        assertEquals(ClimbGrade.G6B, total.highestGrade)
        assertEquals(0, totalCounts[ClimbGrade.G1])
        assertEquals(3, totalCounts[ClimbGrade.G4C])
        assertEquals(51, totalCounts[ClimbGrade.G6A])
        assertEquals(9, totalCounts[ClimbGrade.G6B])
        assertEquals(0, totalCounts[ClimbGrade.G9A])

        val lastWeek = repository.getProfileStats(TimePeriod.LAST_WEEK).first()
        val weekCounts = lastWeek.gradePyramid.associate { it.grade to it.count }
        assertEquals(ClimbGrade.G6A, lastWeek.highestGrade)
        assertEquals(4, weekCounts[ClimbGrade.G5C])
        assertEquals(0, weekCounts[ClimbGrade.G6B])

        val lastMonth = repository.getProfileStats(TimePeriod.LAST_MONTH).first()
        val monthCounts = lastMonth.gradePyramid.associate { it.grade to it.count }
        assertEquals(ClimbGrade.G6B, lastMonth.highestGrade)
        assertEquals(10, monthCounts[ClimbGrade.G5C_PLUS])
        assertEquals(1, monthCounts[ClimbGrade.G6B])
    }
}
