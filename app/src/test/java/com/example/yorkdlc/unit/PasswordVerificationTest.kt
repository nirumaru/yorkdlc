package com.example.yorkdlc.unit

import at.favre.lib.crypto.bcrypt.BCrypt
import org.junit.Assert.*
import org.junit.Test

class PasswordVerificationTest {

    @Test
    fun correctPasswordVerifiesSuccessfully() {
        val password = "SecurePass123!"
        val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        assertTrue(BCrypt.verifyer().verify(password.toCharArray(), hash).verified)
    }

    @Test
    fun wrongPasswordFailsVerification() {
        val password = "SecurePass123!"
        val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        assertFalse(BCrypt.verifyer().verify("WrongPassword".toCharArray(), hash).verified)
    }

    @Test
    fun emptyPasswordFailsVerification() {
        val hash = BCrypt.withDefaults().hashToString(12, "SomePassword".toCharArray())
        assertFalse(BCrypt.verifyer().verify("".toCharArray(), hash).verified)
    }

    @Test
    fun samePasswordProducesDifferentHashesDueToSalt() {
        val password = "MyPassword"
        val hash1 = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        val hash2 = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        assertNotEquals("BCrypt salts should produce unique hashes", hash1, hash2)
        assertTrue(BCrypt.verifyer().verify(password.toCharArray(), hash1).verified)
        assertTrue(BCrypt.verifyer().verify(password.toCharArray(), hash2).verified)
    }

    @Test
    fun hashDoesNotContainPlainTextPassword() {
        val password = "SuperSecret"
        val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        assertFalse(hash.contains(password))
    }
}
