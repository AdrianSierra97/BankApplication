package com.example.bankapplication.sdk.core.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

public class PasswordHasherTest {

    @Test
    public fun hashPassword_generatesValidHashAndSalt() {
        val password = "MySecurePassword123!"
        val hashedPassword = PasswordHasher.hashPassword(password)

        assertNotNull(hashedPassword.hash)
        assertNotNull(hashedPassword.salt)
        assertTrue(hashedPassword.hash.isNotBlank())
        assertTrue(hashedPassword.salt.isNotBlank())
        assertEquals(PasswordHasher.DEFAULT_ITERATIONS, hashedPassword.iterations)
    }

    @Test
    public fun verifyPassword_correctPassword_returnsTrue() {
        val password = "MySecurePassword123!"
        val hashedPassword = PasswordHasher.hashPassword(password)

        val isValid = PasswordHasher.verifyPassword(password, hashedPassword)
        assertTrue(isValid)
    }

    @Test
    public fun verifyPassword_incorrectPassword_returnsFalse() {
        val password = "MySecurePassword123!"
        val hashedPassword = PasswordHasher.hashPassword(password)

        val isValid = PasswordHasher.verifyPassword("WrongPassword", hashedPassword)
        assertFalse(isValid)
    }

    @Test
    public fun verifyPassword_tamperedHash_returnsFalse() {
        val password = "MySecurePassword123!"
        val hashedPassword = PasswordHasher.hashPassword(password)
        val tampered = hashedPassword.copy(hash = hashedPassword.hash + "a")

        val isValid = PasswordHasher.verifyPassword(password, tampered)
        assertFalse(isValid)
    }

    @Test
    public fun hashPassword_differentSalts_produceDifferentHashes() {
        val password = "SamePassword"
        val hash1 = PasswordHasher.hashPassword(password)
        val hash2 = PasswordHasher.hashPassword(password)

        assertNotEquals(hash1.salt, hash2.salt)
        assertNotEquals(hash1.hash, hash2.hash)
    }

    @Test(expected = IllegalArgumentException::class)
    public fun hashPassword_emptyPassword_throwsException() {
        PasswordHasher.hashPassword("")
    }
}
