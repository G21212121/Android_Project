package com.boulderingapp.domain.repository

import kotlinx.coroutines.flow.Flow

sealed interface AuthResult {
    data object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

// Logowanie, rejestracja, reset i zmiana hasła/e-maila, wylogowanie
interface AuthRepository {
    fun observeActiveUserId(): Flow<String?>
    suspend fun ensureInitialized()
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(email: String, password: String): AuthResult
    suspend fun changePassword(oldPassword: String, newPassword: String): AuthResult
    suspend fun changeEmail(newEmail: String, currentPassword: String): AuthResult
    suspend fun resetPassword(email: String, newPassword: String): AuthResult
    suspend fun logout()
}
