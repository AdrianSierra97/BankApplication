package com.example.bankapplication.sdk.core.session

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
public class SessionManagerTest {

    private lateinit var sessionManager: SessionManager

    @Before
    public fun setUp() {
        sessionManager = SessionManager(timeProvider = { 1700000000000L })
    }

    @Test
    public fun initialSession_isNull() {
        assertNull(sessionManager.getActiveSession())
        assertNull(sessionManager.currentSession.value)
    }

    @Test
    public fun startSession_updatesSessionState() {
        val session = sessionManager.startSession("user_123", "session_abc")

        assertEquals("user_123", session.userId)
        assertEquals("session_abc", session.sessionId)
        assertEquals(1700000000000L, session.timestamp)

        assertEquals(session, sessionManager.getActiveSession())
        assertEquals(session, sessionManager.currentSession.value)
    }

    @Test
    public fun clearSession_resetsSessionToNull() {
        sessionManager.startSession("user_123", "session_abc")
        assertNotNull(sessionManager.getActiveSession())

        sessionManager.clearSession()

        assertNull(sessionManager.getActiveSession())
        assertNull(sessionManager.currentSession.value)
    }

    @Test
    public fun concurrentSessionUpdates_handledThreadSafely() = runTest {
        val deferreds = (1..50).map { i ->
            async {
                sessionManager.startSessionAsync("user_$i", "session_$i")
            }
        }
        deferreds.awaitAll()

        val activeSession = sessionManager.getActiveSession()
        assertNotNull(activeSession)
        assertNotNull(sessionManager.currentSession.value)
    }

    @Test(expected = IllegalArgumentException::class)
    public fun startSession_blankUserId_throwsException() {
        sessionManager.startSession("", "session_abc")
    }

    @Test(expected = IllegalArgumentException::class)
    public fun startSession_blankSessionId_throwsException() {
        sessionManager.startSession("user_123", "")
    }
}
