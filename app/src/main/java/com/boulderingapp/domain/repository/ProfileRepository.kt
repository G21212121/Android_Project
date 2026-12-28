package com.boulderingapp.domain.repository

import com.boulderingapp.domain.model.BodyWeightEntry
import com.boulderingapp.domain.model.ProfileStats
import com.boulderingapp.domain.model.TimePeriod
import com.boulderingapp.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

// Dane profilu użytkownika oraz statystyki (licznik Top/Flash, piramida stopni, historia BW)
interface ProfileRepository {
    fun getUserProfile(): Flow<UserProfile>
    fun getProfileStats(period: TimePeriod): Flow<ProfileStats>
    fun getBodyWeightHistory(): Flow<List<BodyWeightEntry>>
    suspend fun updateUsername(username: String)
    suspend fun updateEmail(email: String)
    suspend fun updateBodyWeight(bodyWeightKg: Float?)
    suspend fun updateAvatar(avatarUrl: String)
    suspend fun resetAvatar()
    suspend fun updateDarkTheme(isDarkTheme: Boolean)
    suspend fun updateAnimationFps(animationFps: Int?)
}
