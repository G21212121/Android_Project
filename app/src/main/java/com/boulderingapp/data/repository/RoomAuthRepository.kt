package com.boulderingapp.data.repository

import com.boulderingapp.data.local.BoulderingDatabase
import com.boulderingapp.data.local.entity.UserEntity
import com.boulderingapp.data.local.security.PasswordHasher
import com.boulderingapp.data.local.session.LocalUserSessionManager
import com.boulderingapp.domain.repository.AuthRepository
import com.boulderingapp.domain.repository.AuthResult
import com.boulderingapp.utils.PasswordValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomAuthRepository @Inject constructor(
    private val database: BoulderingDatabase,
    private val sessionManager: LocalUserSessionManager
) : AuthRepository {

    override fun observeActiveUserId(): Flow<String?> =
        sessionManager.observeActiveUserId()

    override suspend fun ensureInitialized() {
        withContext(Dispatchers.IO) {
            sessionManager.ensureInitialized()
        }
    }

    override suspend fun login(email: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            sessionManager.ensureInitialized()
            val normalizedEmail = email.trim()
            val validationError = PasswordValidator.validateLogin(normalizedEmail, password)
            if (validationError != null) {
                return@withContext AuthResult.Error(validationError)
            }

            val user = database.userDao().getUserByEmail(normalizedEmail)
                ?: return@withContext AuthResult.Error("Invalid email or password")

            val matches = PasswordHasher.verifyPassword(
                password = password,
                expectedHashBase64 = user.passwordHash,
                saltBase64 = user.passwordSalt
            )
            if (!matches) {
                return@withContext AuthResult.Error("Invalid email or password")
            }

            sessionManager.setActiveUser(user.id)
            AuthResult.Success
        }

    override suspend fun register(email: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            sessionManager.ensureInitialized()
            val normalizedEmail = email.trim()
            val validationError = PasswordValidator.validateRegistration(normalizedEmail, password, password)
            if (validationError != null) {
                return@withContext AuthResult.Error(validationError)
            }

            val userDao = database.userDao()
            if (userDao.getUserByEmail(normalizedEmail) != null) {
                return@withContext AuthResult.Error("An account with this email already exists")
            }

            val now = System.currentTimeMillis()
            val hashed = PasswordHasher.hashPassword(password)
            val newUserId = UUID.randomUUID().toString()
            val derivedUsername = normalizedEmail.substringBefore("@").ifBlank { "Climber" }

            userDao.insertUser(
                UserEntity(
                    id = newUserId,
                    email = normalizedEmail,
                    username = derivedUsername,
                    passwordHash = hashed.hashBase64,
                    passwordSalt = hashed.saltBase64,
                    avatarUri = null,
                    bodyWeightKg = null,
                    isDarkTheme = true,
                    animationFps = 60,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            sessionManager.setActiveUser(newUserId)
            AuthResult.Success
        }

    override suspend fun changePassword(oldPassword: String, newPassword: String): AuthResult =
        withContext(Dispatchers.IO) {
            val validationError = PasswordValidator.validateChangePassword(
                oldPassword = oldPassword,
                newPassword = newPassword,
                confirmNewPassword = newPassword
            )
            if (validationError != null) {
                return@withContext AuthResult.Error(validationError)
            }

            val userId = sessionManager.getActiveUserId()
                ?: return@withContext AuthResult.Error("No active user session")
            val userDao = database.userDao()
            val user = userDao.getUserById(userId)
                ?: return@withContext AuthResult.Error("User account not found")

            val matches = PasswordHasher.verifyPassword(
                password = oldPassword,
                expectedHashBase64 = user.passwordHash,
                saltBase64 = user.passwordSalt
            )
            if (!matches) {
                return@withContext AuthResult.Error("Current password is incorrect")
            }

            val updatedHash = PasswordHasher.hashPassword(newPassword)
            userDao.updatePassword(
                userId = user.id,
                passwordHash = updatedHash.hashBase64,
                passwordSalt = updatedHash.saltBase64,
                updatedAtMillis = System.currentTimeMillis()
            )
            AuthResult.Success
        }

    override suspend fun changeEmail(newEmail: String, currentPassword: String): AuthResult =
        withContext(Dispatchers.IO) {
            val normalizedEmail = newEmail.trim()
            val validationError = PasswordValidator.validateChangeEmail(normalizedEmail, currentPassword)
            if (validationError != null) {
                return@withContext AuthResult.Error(validationError)
            }

            val userId = sessionManager.getActiveUserId()
                ?: return@withContext AuthResult.Error("No active user session")
            val userDao = database.userDao()
            val user = userDao.getUserById(userId)
                ?: return@withContext AuthResult.Error("User account not found")

            val matches = PasswordHasher.verifyPassword(
                password = currentPassword,
                expectedHashBase64 = user.passwordHash,
                saltBase64 = user.passwordSalt
            )
            if (!matches) {
                return@withContext AuthResult.Error("Current password is incorrect")
            }

            val existing = userDao.getUserByEmail(normalizedEmail)
            if (existing != null && existing.id != user.id) {
                return@withContext AuthResult.Error("An account with this email already exists")
            }

            userDao.updateEmail(
                userId = user.id,
                email = normalizedEmail,
                updatedAtMillis = System.currentTimeMillis()
            )
            AuthResult.Success
        }

    override suspend fun resetPassword(email: String, newPassword: String): AuthResult =
        withContext(Dispatchers.IO) {
            sessionManager.ensureInitialized()
            val normalizedEmail = email.trim()
            if (normalizedEmail.isEmpty()) {
                return@withContext AuthResult.Error("Email address cannot be empty")
            }
            val validationError = PasswordValidator.validate(newPassword)
            if (validationError != null) {
                return@withContext AuthResult.Error(validationError)
            }

            val userDao = database.userDao()
            val user = userDao.getUserByEmail(normalizedEmail)
                ?: return@withContext AuthResult.Error("No account found for this email")

            val updatedHash = PasswordHasher.hashPassword(newPassword)
            userDao.updatePassword(
                userId = user.id,
                passwordHash = updatedHash.hashBase64,
                passwordSalt = updatedHash.saltBase64,
                updatedAtMillis = System.currentTimeMillis()
            )
            AuthResult.Success
        }

    override suspend fun logout() {
        withContext(Dispatchers.IO) {
            sessionManager.setActiveUser(null)
        }
    }
}
