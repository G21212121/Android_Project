package com.boulderingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.boulderingapp.data.local.entity.BodyWeightEntryEntity
import com.boulderingapp.data.local.entity.LocalSessionEntity
import com.boulderingapp.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Upsert
    suspend fun upsertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query(
        """
        SELECT u.* FROM users u
        INNER JOIN local_session s ON u.id = s.activeUserId
        WHERE s.id = :singletonId
        LIMIT 1
        """
    )
    fun observeActiveUser(singletonId: Int = LocalSessionEntity.SINGLETON_ID): Flow<UserEntity?>

    @Query("UPDATE users SET username = :username, updatedAtMillis = :updatedAtMillis WHERE id = :userId")
    suspend fun updateUsername(userId: String, username: String, updatedAtMillis: Long)

    @Query("UPDATE users SET email = :email, updatedAtMillis = :updatedAtMillis WHERE id = :userId")
    suspend fun updateEmail(userId: String, email: String, updatedAtMillis: Long)

    @Query(
        """
        UPDATE users
        SET passwordHash = :passwordHash, passwordSalt = :passwordSalt, updatedAtMillis = :updatedAtMillis
        WHERE id = :userId
        """
    )
    suspend fun updatePassword(
        userId: String,
        passwordHash: String,
        passwordSalt: String,
        updatedAtMillis: Long
    )

    @Query("UPDATE users SET avatarUri = :avatarUri, updatedAtMillis = :updatedAtMillis WHERE id = :userId")
    suspend fun updateAvatarUri(userId: String, avatarUri: String?, updatedAtMillis: Long)

    @Query("UPDATE users SET bodyWeightKg = :bodyWeightKg, updatedAtMillis = :updatedAtMillis WHERE id = :userId")
    suspend fun updateBodyWeight(userId: String, bodyWeightKg: Float?, updatedAtMillis: Long)

    @Query("UPDATE users SET isDarkTheme = :isDarkTheme, updatedAtMillis = :updatedAtMillis WHERE id = :userId")
    suspend fun updateDarkTheme(userId: String, isDarkTheme: Boolean, updatedAtMillis: Long)

    @Query("UPDATE users SET animationFps = :animationFps, updatedAtMillis = :updatedAtMillis WHERE id = :userId")
    suspend fun updateAnimationFps(userId: String, animationFps: Int?, updatedAtMillis: Long)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)

    // --- Sesja lokalna (aktualnie zalogowany użytkownik i tokeny) ---

    @Query("SELECT * FROM local_session WHERE id = :singletonId LIMIT 1")
    fun observeLocalSession(singletonId: Int = LocalSessionEntity.SINGLETON_ID): Flow<LocalSessionEntity?>

    @Query("SELECT * FROM local_session WHERE id = :singletonId LIMIT 1")
    suspend fun getLocalSession(singletonId: Int = LocalSessionEntity.SINGLETON_ID): LocalSessionEntity?

    @Upsert
    suspend fun upsertLocalSession(session: LocalSessionEntity)

    @Query("DELETE FROM local_session")
    suspend fun clearLocalSession()

    // --- Historia masy ciała (BW) ---

    @Upsert
    suspend fun upsertBodyWeightEntry(entry: BodyWeightEntryEntity)

    @Query("SELECT * FROM body_weight_history WHERE userId = :userId ORDER BY recordedAtMillis DESC")
    fun observeBodyWeightHistory(userId: String): Flow<List<BodyWeightEntryEntity>>

    @Query(
        """
        DELETE FROM body_weight_history
        WHERE userId = :userId AND recordedAtMillis >= :startMillis AND recordedAtMillis < :endMillis
        """
    )
    suspend fun deleteBodyWeightEntriesInRange(
        userId: String,
        startMillis: Long,
        endMillis: Long
    )

    @Query("DELETE FROM body_weight_history WHERE id = :entryId")
    suspend fun deleteBodyWeightEntry(entryId: String)
}
