package com.boulderingapp.data.repository

import com.boulderingapp.domain.model.ClimbGrade
import com.boulderingapp.domain.model.GradePyramidItem
import com.boulderingapp.domain.model.ProfileStats
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.domain.model.UserProfile
import com.boulderingapp.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Tymczasowa implementacja [ProfileRepository] z przykładowymi danymi w pamięci RAM.
 * Zostanie później podmieniona na implementację z Room / Firebase bez zmian w ViewModelu i UI.
 */
@Singleton
class FakeProfileRepository @Inject constructor() : ProfileRepository {

    private val _userProfile = MutableStateFlow(createInitialUserProfile())

    override fun getUserProfile(): Flow<UserProfile> = _userProfile.asStateFlow()

    override fun getProfileStats(period: TimePeriod): Flow<ProfileStats> =
        flowOf(createSampleStats(period))

    override suspend fun updateUsername(username: String) {
        val trimmed = username.trim()
        if (trimmed.isNotEmpty()) {
            _userProfile.update { it.copy(username = trimmed) }
        }
    }

    override suspend fun updateBodyWeight(bodyWeightKg: Float?) {
        _userProfile.update { it.copy(bodyWeightKg = bodyWeightKg) }
    }

    override suspend fun updateAvatar(avatarUrl: String) {
        _userProfile.update { it.copy(avatarUrl = avatarUrl) }
    }

    override suspend fun resetAvatar() {
        _userProfile.update { it.copy(avatarUrl = null) }
    }

    companion object {
        private val PYRAMID_GRADES = ClimbGrade.entries.filter { it != ClimbGrade.UNKNOWN }

        private val DEFAULT_PYRAMID_COUNTS: Map<ClimbGrade, Int> = mapOf(
            ClimbGrade.G4C to 3,
            ClimbGrade.G5A to 16,
            ClimbGrade.G5A_PLUS to 8,
            ClimbGrade.G5B to 24,
            ClimbGrade.G5B_PLUS to 12,
            ClimbGrade.G5C to 29,
            ClimbGrade.G5C_PLUS to 43,
            ClimbGrade.G6A to 51,
            ClimbGrade.G6A_PLUS to 29,
            ClimbGrade.G6B to 9,
            ClimbGrade.G6B_PLUS to 0
        )

        private val LAST_WEEK_PYRAMID_COUNTS: Map<ClimbGrade, Int> = mapOf(
            ClimbGrade.G4C to 0,
            ClimbGrade.G5A to 2,
            ClimbGrade.G5A_PLUS to 1,
            ClimbGrade.G5B to 3,
            ClimbGrade.G5B_PLUS to 1,
            ClimbGrade.G5C to 4,
            ClimbGrade.G5C_PLUS to 2,
            ClimbGrade.G6A to 1,
            ClimbGrade.G6A_PLUS to 0,
            ClimbGrade.G6B to 0,
            ClimbGrade.G6B_PLUS to 0
        )

        private val LAST_MONTH_PYRAMID_COUNTS: Map<ClimbGrade, Int> = mapOf(
            ClimbGrade.G4C to 1,
            ClimbGrade.G5A to 4,
            ClimbGrade.G5A_PLUS to 2,
            ClimbGrade.G5B to 6,
            ClimbGrade.G5B_PLUS to 3,
            ClimbGrade.G5C to 8,
            ClimbGrade.G5C_PLUS to 10,
            ClimbGrade.G6A to 7,
            ClimbGrade.G6A_PLUS to 3,
            ClimbGrade.G6B to 1,
            ClimbGrade.G6B_PLUS to 0
        )

        private fun buildPyramid(countsByGrade: Map<ClimbGrade, Int>): List<GradePyramidItem> =
            PYRAMID_GRADES.map { grade ->
                GradePyramidItem(grade = grade, count = countsByGrade[grade] ?: 0)
            }

        private fun defaultGradePyramid(): List<GradePyramidItem> =
            buildPyramid(DEFAULT_PYRAMID_COUNTS)

        fun createInitialUserProfile(): UserProfile = UserProfile(
            username = "Profile name",
            avatarUrl = null,
            bodyWeightKg = 70f
        )

        fun createSampleStats(period: TimePeriod): ProfileStats {
            val pyramid = when (period) {
                TimePeriod.TOTAL -> defaultGradePyramid()
                TimePeriod.LAST_WEEK -> buildPyramid(LAST_WEEK_PYRAMID_COUNTS)
                TimePeriod.LAST_MONTH -> buildPyramid(LAST_MONTH_PYRAMID_COUNTS)
                TimePeriod.LAST_YEAR -> defaultGradePyramid()
            }
            val (topCount, flashCount) = when (period) {
                TimePeriod.TOTAL -> 303 to 147
                TimePeriod.LAST_WEEK -> 14 to 6
                TimePeriod.LAST_MONTH -> 45 to 21
                TimePeriod.LAST_YEAR -> 224 to 109
            }
            return ProfileStats(
                period = period,
                highestGrade = pyramid.lastOrNull { it.count > 0 }?.grade,
                topCount = topCount,
                flashCount = flashCount,
                gradePyramid = pyramid
            )
        }
    }
}
