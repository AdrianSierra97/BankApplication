package com.example.bankapplication.sdk.auth.inactivity

import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
public class InactivityTimerManagerTest {

    private lateinit var sessionManager: SessionManager
    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    public fun setUp() {
        sessionManager = SessionManager()
        sessionManager.clearSession()
    }

    @Test
    public fun timerExpiration_clearsSessionAndTriggersListener() = testScope.runTest {
        sessionManager.startSession("usr_123", "sess_456")
        assertNotNull(sessionManager.getActiveSession())

        var listenerCalled = false
        val timerManager = InactivityTimerManager(
            timeoutMs = 1000L,
            sessionManager = sessionManager,
            coroutineScope = this
        )
        timerManager.onExpirationListener = { listenerCalled = true }

        timerManager.start()
        assertFalse(timerManager.isExpired.value)

        advanceTimeBy(1001L)

        assertTrue(timerManager.isExpired.value)
        assertNull(sessionManager.getActiveSession())
        assertTrue(listenerCalled)
    }

    @Test
    public fun userInteraction_resetsInactivityTimer() = testScope.runTest {
        sessionManager.startSession("usr_123", "sess_456")

        val timerManager = InactivityTimerManager(
            timeoutMs = 1000L,
            sessionManager = sessionManager,
            coroutineScope = this
        )

        timerManager.start()
        advanceTimeBy(500L)
        assertFalse(timerManager.isExpired.value)

        // Reset timer at 500ms
        timerManager.onUserInteraction()

        advanceTimeBy(600L) // Total 1100ms from start, but only 600ms from reset
        assertFalse(timerManager.isExpired.value)

        advanceTimeBy(500L) // Now passed 1000ms from reset
        assertTrue(timerManager.isExpired.value)
        assertNull(sessionManager.getActiveSession())
    }

    @Test
    public fun stop_cancelsInactivityTimer() = testScope.runTest {
        sessionManager.startSession("usr_123", "sess_456")

        val timerManager = InactivityTimerManager(
            timeoutMs = 1000L,
            sessionManager = sessionManager,
            coroutineScope = this
        )

        timerManager.start()
        advanceTimeBy(500L)
        timerManager.stop()

        advanceTimeBy(1000L)
        assertFalse(timerManager.isExpired.value)
        assertNotNull(sessionManager.getActiveSession())
    }
}
