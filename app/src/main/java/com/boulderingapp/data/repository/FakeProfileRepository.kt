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

    override suspend fun updateAvatar(avatarUrl: String) {
        _userProfile.update { it.copy(avatarUrl = avatarUrl) }
    }

    override suspend fun resetAvatar() {
        _userProfile.update { it.copy(avatarUrl = null) }
    }

    companion object {
        private val PYRAMID_GRADES = listOf(
            ClimbGrade.G4C,
            ClimbGrade.G5A,
            ClimbGrade.G5A_PLUS,
            ClimbGrade.G5B,
            ClimbGrade.G5B_PLUS,
            ClimbGrade.G5C,
            ClimbGrade.G5C_PLUS,
            ClimbGrade.G6A,
            ClimbGrade.G6A_PLUS,
            ClimbGrade.G6B,
            ClimbGrade.G6B_PLUS
        )

        private fun buildPyramid(vararg counts: Int): List<GradePyramidItem> =
            PYRAMID_GRADES.mapIndexed { index, grade ->
                GradePyramidItem(grade = grade, count = counts.getOrElse(index) { 0 })
            }

        private fun defaultGradePyramid(): List<GradePyramidItem> =
            buildPyramid(3, 16, 8, 24, 12, 29, 43, 51, 29, 9, 0)

        fun createInitialUserProfile(): UserProfile = UserProfile(
            username = "Profile name",
            avatarUrl = null
        )

        fun createSampleStats(period: TimePeriod): ProfileStats {
            val pyramid = when (period) {
                TimePeriod.TOTAL -> defaultGradePyramid()
                TimePeriod.LAST_WEEK -> buildPyramid(0, 2, 1, 3, 1, 4, 2, 1, 0, 0, 0)
                TimePeriod.LAST_MONTH -> buildPyramid(1, 4, 2, 6, 3, 8, 10, 7, 3, 1, 0)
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
