package com.boulderingapp.data.repository

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.HomeCalendarData
import com.boulderingapp.domain.repository.HomeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tymczasowa implementacja [HomeRepository] dostarczająca przykładowe dane kalendarza i serii tygodni.
 * Po dodaniu Room / backendu zostanie podmieniona w [com.boulderingapp.di.RepositoryModule].
 */
@Singleton
class FakeHomeRepository @Inject constructor() : HomeRepository {

    private val _calendarData = MutableStateFlow(createSampleCalendarData())

    override fun getCalendarData(): Flow<HomeCalendarData> = _calendarData.asStateFlow()

    companion object {
        fun createSampleCalendarData(referenceMonth: YearMonth = YearMonth.now()): HomeCalendarData {
            val previousMonth = referenceMonth.minusMonths(1)
            val mockupMonth = YearMonth.of(2025, 9)

            val entries = buildMap {
                putAll(sampleMonthWorkouts(referenceMonth))
                put(previousMonth.atDay(6), ClimbGrade.G5B)
                put(previousMonth.atDay(14), ClimbGrade.G5C_PLUS)
                put(previousMonth.atDay(22), ClimbGrade.G6A)
                putAll(sampleMonthWorkouts(mockupMonth))
            }

            return HomeCalendarData(
                weeksStreak = 21,
                workoutGradesByDate = entries
            )
        }

        private fun sampleMonthWorkouts(month: YearMonth): Map<LocalDate, ClimbGrade> = mapOf(
            month.atDay(3) to ClimbGrade.G5C,
            month.atDay(5) to ClimbGrade.G5A,
            month.atDay(9) to ClimbGrade.G6A_PLUS,
            month.atDay(12) to ClimbGrade.G5C_PLUS
        )
    }
}
