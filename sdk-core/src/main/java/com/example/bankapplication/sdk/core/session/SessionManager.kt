package com.example.bankapplication.sdk.core.session

import com.example.bankapplication.sdk.core.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicReference

public class SessionManager(
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {
    private val sessionRef: AtomicReference<UserSession?> = AtomicReference(null)
    private val _currentSession: MutableStateFlow<UserSession?> = MutableStateFlow(null)

    public val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    private val mutex: Mutex = Mutex()

    public fun startSession(userId: String, sessionId: String): UserSession {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        require(sessionId.isNotBlank()) { "sessionId cannot be blank" }

        val newSession = UserSession(
            userId = userId,
            sessionId = sessionId,
            timestamp = timeProvider()
        )

        sessionRef.set(newSession)
        _currentSession.value = newSession
        return newSession
    }

    public suspend fun startSessionAsync(userId: String, sessionId: String): UserSession {
        return mutex.withLock {
            startSession(userId, sessionId)
        }
    }

    public fun getActiveSession(): UserSession? {
        return sessionRef.get()
    }

    public fun clearSession() {
        sessionRef.set(null)
        _currentSession.value = null
    }

    public suspend fun clearSessionAsync() {
        mutex.withLock {
            clearSession()
        }
    }

    public companion object {
        private val _instance: SessionManager by lazy { SessionManager() }
        public fun getInstance(): SessionManager = _instance
    }
}
