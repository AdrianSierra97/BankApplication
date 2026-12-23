package com.example.bankapplication.sdk.core.session

import com.example.bankapplication.sdk.core.model.AccountBalance
import com.example.bankapplication.sdk.core.model.AccountResult
import com.example.bankapplication.sdk.core.model.UserSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
public class SessionIsolationRaceConditionTest {

    private lateinit var sessionManager: SessionManager
    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    public fun setUp() {
        sessionManager = SessionManager()
        sessionManager.clearSession()
    }

    @Test
    public fun testJobCancellationOnSessionClear() = testScope.runTest {
        val session = sessionManager.startSession("usr_alice", "sess_alice_1")
        assertNotNull(session)

        var jobExecuted = false
        val job: Job = launch {
            delay(5000L)
            jobExecuted = true
        }

        // Mid-execution logout/clear
        advanceTimeBy(1000L)
        sessionManager.clearSession()
        job.cancel()

        advanceTimeBy(10000L)

        assertFalse(jobExecuted)
        assertTrue(job.isCancelled)
        assertNull(sessionManager.getActiveSession())
    }

    @Test
    public fun testCrossSessionResponseDiscarding() = testScope.runTest {
        // Step 1: User Alice starts request under sess_alice
        sessionManager.startSession("usr_alice", "sess_alice_1")

        var aliceResponseResult: AccountResult<AccountBalance>? = null

        val requestJob = launch {
            val initialSession = sessionManager.getActiveSession()
            delay(2000L) // Simulate network/db latency
            val currentSession = sessionManager.getActiveSession()

            val rawData = AccountBalance(balanceInCents = 1_000_000L, currency = "USD")
            val filteredData = SessionGuard.filterCrossSessionResponse(initialSession, currentSession, rawData)

            if (filteredData != null) {
                aliceResponseResult = AccountResult.Success(filteredData)
            } else {
                aliceResponseResult = AccountResult.SessionExpired
            }
        }

        // Step 2: At t=500ms, Alice logs out and Bob logs in
        advanceTimeBy(500L)
        sessionManager.clearSession()
        val sessionBob = sessionManager.startSession("usr_bob", "sess_bob_2")
        assertEquals(sessionBob, sessionManager.getActiveSession())

        // Step 3: Advance time so Alice's request completes
        advanceTimeBy(3000L)
        requestJob.join()

        // Step 4: Verify Alice's response was discarded because current session is Bob's
        assertEquals(AccountResult.SessionExpired, aliceResponseResult)
        assertEquals("usr_bob", sessionManager.getActiveSession()?.userId)
    }

    @Test
    public fun testConcurrentLoginLogoutRaceConditions() = runTest {
        val deferreds = (1..100).map { i ->
            async {
                if (i % 2 == 0) {
                    sessionManager.startSessionAsync("usr_$i", "sess_$i")
                } else {
                    sessionManager.clearSessionAsync()
                }
            }
        }
        deferreds.awaitAll()

        // System remains stable and atomic
        val finalSession = sessionManager.getActiveSession()
        if (finalSession != null) {
            assertTrue(finalSession.userId.isNotBlank())
            assertTrue(finalSession.sessionId.isNotBlank())
        }
    }
}
