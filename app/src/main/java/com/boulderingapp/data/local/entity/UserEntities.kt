package com.boulderingapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val username: String,
    val passwordHash: String,
    val passwordSalt: String,
    val avatarUri: String? = null,
    val bodyWeightKg: Float? = null,
    val isDarkTheme: Boolean = true,
    val animationFps: Int? = 60,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "local_session",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["activeUserId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["activeUserId"])
    ]
)
data class LocalSessionEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val activeUserId: String? = null,
    val authToken: String? = null,
    val refreshToken: String? = null,
    val updatedAtMillis: Long
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

@Entity(
    tableName = "body_weight_history",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["recordedAtMillis"])
    ]
)
data class BodyWeightEntryEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val weightKg: Float,
    val recordedAtMillis: Long
)
