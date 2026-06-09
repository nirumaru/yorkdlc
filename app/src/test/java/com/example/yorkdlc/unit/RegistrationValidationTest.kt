package com.example.yorkdlc.unit

import org.junit.Assert.*
import org.junit.Test

/**
 * Tests the validation rules in RegisterViewModel.register().
 * Extracted here as pure logic to run without Android framework.
 */
class RegistrationValidationTest {

    /** Mirrors RegisterViewModel.register() validation block. */
    private fun validate(username: String, displayName: String, password: String, confirm: String): String? {
        if (username.isBlank() || displayName.isBlank() || password.isBlank()) return "All fields are required"
        if (password != confirm) return "Passwords do not match"
        return null
    }

    @Test
    fun blankUsernameFailsWithRequiredMessage() {
        assertEquals("All fields are required", validate("", "John", "pass", "pass"))
    }

    @Test
    fun whitespaceOnlyUsernameFailsWithRequiredMessage() {
        assertEquals("All fields are required", validate("   ", "John", "pass", "pass"))
    }

    @Test
    fun blankDisplayNameFailsWithRequiredMessage() {
        assertEquals("All fields are required", validate("john", "", "pass", "pass"))
    }

    @Test
    fun blankPasswordFailsWithRequiredMessage() {
        assertEquals("All fields are required", validate("john", "John", "", ""))
    }

    @Test
    fun mismatchedPasswordsFailWithMismatchMessage() {
        assertEquals("Passwords do not match", validate("john", "John", "pass1", "pass2"))
    }

    @Test
    fun validInputsReturnNull() {
        assertNull(validate("john", "John Smith", "securepass", "securepass"))
    }

    @Test
    fun validationAllowsPasswordsWithSpecialCharacters() {
        assertNull(validate("user1", "User One", "P@\$sw0rd!", "P@\$sw0rd!"))
    }
}
