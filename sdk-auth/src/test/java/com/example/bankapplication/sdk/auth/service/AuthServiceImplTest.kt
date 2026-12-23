package com.example.bankapplication.sdk.auth.service

import com.example.bankapplication.sdk.auth.crypto.MockCredentials
import com.example.bankapplication.sdk.auth.lockout.LockoutManager
import com.example.bankapplication.sdk.core.model.AuthResult
import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
public class AuthServiceImplTest {

    private lateinit var sessionManager: SessionManager
    private lateinit var lockoutManager: LockoutManager
    private lateinit var authService: AuthServiceImpl

    @Before
    public fun setUp() {
        sessionManager = SessionManager()
        sessionManager.clearSession()
        lockoutManager = LockoutManager(maxAttempts = 5)
        lockoutManager.clearAll()
        MockCredentials.clear()
        authService = AuthServiceImpl(
            sessionManager = sessionManager,
            lockoutManager = lockoutManager
        )
    }

    @Test
    public fun authenticate_correctCredentials_returnsSuccess() = runTest {
        val result = authService.authenticate("user123", "SecurePass123!")

        assertTrue(result is AuthResult.Success)
        val successResult = result as AuthResult.Success
        assertEquals("usr_user123", successResult.session.userId)
        assertNotNull(successResult.session.sessionId)
        assertNotNull(sessionManager.getActiveSession())
        assertEquals(successResult.session, sessionManager.getActiveSession())
    }

    @Test
    public fun authenticate_incorrectPassword_returnsInvalidCredentialsAndIncrementsLockout() = runTest {
        val result = authService.authenticate("user123", "WrongPassword")

        assertTrue(result is AuthResult.InvalidCredentials)
        assertEquals(1, lockoutManager.getFailedAttempts("user123"))
        assertNull(sessionManager.getActiveSession())
    }

    @Test
    public fun authenticate_fiveConsecutiveFailedAttempts_locksAccount() = runTest {
        repeat(4) {
            val res = authService.authenticate("user123", "WrongPassword")
            assertTrue(res is AuthResult.InvalidCredentials)
        }

        val fifthResult = authService.authenticate("user123", "WrongPassword")
        assertTrue(fifthResult is AuthResult.AccountLocked)
        assertTrue(lockoutManager.isLocked("user123"))

        // Subsequent attempt without checking pass
        val sixthResult = authService.authenticate("user123", "SecurePass123!")
        assertTrue(sixthResult is AuthResult.AccountLocked)
    }

    @Test
    public fun authenticate_successfulLogin_resetsFailedAttempts() = runTest {
        repeat(3) {
            authService.authenticate("user123", "WrongPassword")
        }
        assertEquals(3, lockoutManager.getFailedAttempts("user123"))

        val successResult = authService.authenticate("user123", "SecurePass123!")
        assertTrue(successResult is AuthResult.Success)
        assertEquals(0, lockoutManager.getFailedAttempts("user123"))
    }

    @Test
    public fun authenticate_secondUser_returnsSuccess() = runTest {
        val result = authService.authenticate("user456", "SecurePass456!")

        assertTrue(result is AuthResult.Success)
        val successResult = result as AuthResult.Success
        assertEquals("usr_user456", successResult.session.userId)
        assertNotNull(successResult.session.sessionId)
        assertEquals(successResult.session, sessionManager.getActiveSession())
    }

    @Test
    public fun logout_clearsSessionAndResponse() = runTest {
        authService.authenticate("user123", "SecurePass123!")
        assertNotNull(sessionManager.getActiveSession())
        assertNotNull(authService.getCurrentResponse())

        authService.logout()

        assertNull(sessionManager.getActiveSession())
        assertNull(authService.getCurrentResponse())
    }
}
