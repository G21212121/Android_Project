package com.boulderingapp.utils

object PasswordValidator {

    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validateLogin(email: String, password: String): String? {
        if (email.isBlank()) {
            return "Email address cannot be empty"
        }
        if (password.isBlank()) {
            return "Password cannot be empty"
        }
        return null
    }

    fun validateRegistration(email: String, password: String, confirmPassword: String): String? {
        if (email.isBlank()) {
            return "Email address cannot be empty"
        }
        return validate(password, confirmPassword)
    }

    fun validateChangePassword(
        oldPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): String? {
        if (oldPassword.isBlank()) {
            return "Old password cannot be empty"
        }
        val newPasswordError = validate(newPassword, confirmNewPassword)
        if (newPasswordError != null) {
            return newPasswordError
        }
        if (oldPassword == newPassword) {
            return "New password must be different from old password"
        }
        return null
    }

    fun validateChangeEmail(
        newEmail: String,
        currentPassword: String
    ): String? {
        val trimmedEmail = newEmail.trim()
        if (trimmedEmail.isEmpty()) {
            return "Email address cannot be empty"
        }
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            return "Please enter a valid email address"
        }
        if (currentPassword.isBlank()) {
            return "Current password cannot be empty"
        }
        return null
    }
    fun validate(password: String, confirmPassword: String? = null): String? {
        if (password.isEmpty()) {
            return "Password cannot be empty"
        }
        if (confirmPassword != null && confirmPassword.isEmpty()) {
            return "Confirm password cannot be empty"
        }
        if (confirmPassword != null && password != confirmPassword) {
            return "Passwords do not match"
        }
        if (password.length < 8) {
            return "Password must be at least 8 characters long"
        }
        if (!password.any { it.isUpperCase() }) {
            return "Password must contain at least one uppercase letter"
        }
        if (!password.any { it.isLowerCase()}) {
            return "Password must contain at least one lowercase letter"
        }
        if (!password.any { it.isDigit() }) {
            return "Password must contain at least one digit"
        }
  /**      if (!password.any { !it.isLetterOrDigit() }) {
            return "Password must contain at least one special character"
        }
  **/

        return null // Brak błędów – hasło jest poprawne
    }
}