package com.boulderingapp.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationUtilsTest {

    @Test
    fun `validateChangeEmail returns error when email is blank`() {
        assertEquals(
            "Email address cannot be empty",
            PasswordValidator.validateChangeEmail("   ", "Secret123")
        )
    }

    @Test
    fun `validateChangeEmail returns error when email format is invalid`() {
        assertEquals(
            "Please enter a valid email address",
            PasswordValidator.validateChangeEmail("invalid-email", "Secret123")
        )
    }

    @Test
    fun `validateChangeEmail returns error when current password is blank`() {
        assertEquals(
            "Current password cannot be empty",
            PasswordValidator.validateChangeEmail("climber@example.com", " ")
        )
    }

    @Test
    fun `validateChangeEmail returns null for valid email and password`() {
        assertNull(
            PasswordValidator.validateChangeEmail("  climber@example.com ", "Secret123")
        )
    }
}
