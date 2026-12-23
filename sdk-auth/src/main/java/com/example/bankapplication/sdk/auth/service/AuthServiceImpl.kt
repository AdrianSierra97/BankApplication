package com.example.bankapplication.sdk.auth.service

import com.example.bankapplication.sdk.auth.crypto.MockCredentials
import com.example.bankapplication.sdk.auth.inactivity.InactivityTimerManager
import com.example.bankapplication.sdk.auth.lockout.LockoutManager
import com.example.bankapplication.sdk.auth.model.AuthResponse
import com.example.bankapplication.sdk.core.crypto.PasswordHasher
import com.example.bankapplication.sdk.core.model.AuthResult
import com.example.bankapplication.sdk.core.model.UserSession
import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

public class AuthServiceImpl(
    private val sessionManager: SessionManager = SessionManager.getInstance(),
    private val lockoutManager: LockoutManager = LockoutManager(),
    private val inactivityTimerManager: InactivityTimerManager = InactivityTimerManager(sessionManager = sessionManager)
) : AuthService {

    private var currentAuthResponse: AuthResponse? = null

    public override suspend fun authenticate(username: String, password: String): AuthResult = withContext(Dispatchers.Default) {
        val trimmedUsername = username.trim()
        if (trimmedUsername.isBlank() || password.isBlank()) {
            return@withContext AuthResult.InvalidCredentials
        }

        if (lockoutManager.isLocked(trimmedUsername)) {
            return@withContext AuthResult.AccountLocked
        }

        val credential = MockCredentials.findByUsername(trimmedUsername)
        if (credential == null) {
            lockoutManager.recordFailedAttempt(trimmedUsername)
            if (lockoutManager.isLocked(trimmedUsername)) {
                return@withContext AuthResult.AccountLocked
            }
            return@withContext AuthResult.InvalidCredentials
        }

        val isPasswordValid = PasswordHasher.verifyPassword(password, credential.hashedPassword)
        if (!isPasswordValid) {
            val failedCount = lockoutManager.recordFailedAttempt(trimmedUsername)
            if (failedCount >= lockoutManager.maxAttempts) {
                return@withContext AuthResult.AccountLocked
            }
            return@withContext AuthResult.InvalidCredentials
        }

        lockoutManager.resetAttempts(trimmedUsername)

        val sessionId = "sess_" + UUID.randomUUID().toString()
        val userSession = sessionManager.startSession(credential.userId, sessionId)
        val authToken = "token_" + UUID.randomUUID().toString()

        val response = AuthResponse(
            userId = credential.userId,
            sessionId = sessionId,
            authToken = authToken,
            session = userSession
        )
        currentAuthResponse = response

        inactivityTimerManager.start()

        return@withContext AuthResult.Success(userSession)
    }

    public override fun getCurrentResponse(): AuthResponse? = currentAuthResponse

    public override fun getAuthToken(): String? = currentAuthResponse?.authToken

    public override fun getCurrentSession(): UserSession? = sessionManager.getActiveSession()

    public override fun logout() {
        inactivityTimerManager.stop()
        currentAuthResponse = null
        sessionManager.clearSession()
    }

    public fun getLockoutManager(): LockoutManager = lockoutManager
    public fun getInactivityTimerManager(): InactivityTimerManager = inactivityTimerManager
}
