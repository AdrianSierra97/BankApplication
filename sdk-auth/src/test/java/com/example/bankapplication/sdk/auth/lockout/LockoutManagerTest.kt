package com.example.bankapplication.sdk.auth.lockout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

public class LockoutManagerTest {

    private lateinit var lockoutManager: LockoutManager

    @Before
    public fun setUp() {
        lockoutManager = LockoutManager(maxAttempts = 5)
        lockoutManager.clearAll()
    }

    @Test
    public fun initialAttempts_isZeroAndNotLocked() {
        assertFalse(lockoutManager.isLocked("user123"))
        assertEquals(0, lockoutManager.getFailedAttempts("user123"))
        assertEquals(5, lockoutManager.getRemainingAttempts("user123"))
    }

    @Test
    public fun recordFailedAttempts_incrementsCounterAndLocksAtMax() {
        assertEquals(1, lockoutManager.recordFailedAttempt("user123"))
        assertEquals(4, lockoutManager.getRemainingAttempts("user123"))
        assertFalse(lockoutManager.isLocked("user123"))

        lockoutManager.recordFailedAttempt("user123") // 2
        lockoutManager.recordFailedAttempt("user123") // 3
        lockoutManager.recordFailedAttempt("user123") // 4
        assertFalse(lockoutManager.isLocked("user123"))

        val fifthAttempt = lockoutManager.recordFailedAttempt("user123") // 5
        assertEquals(5, fifthAttempt)
        assertTrue(lockoutManager.isLocked("user123"))
        assertEquals(0, lockoutManager.getRemainingAttempts("user123"))
    }

    @Test
    public fun resetAttempts_clearsLockout() {
        repeat(5) { lockoutManager.recordFailedAttempt("user123") }
        assertTrue(lockoutManager.isLocked("user123"))

        lockoutManager.resetAttempts("user123")
        assertFalse(lockoutManager.isLocked("user123"))
        assertEquals(0, lockoutManager.getFailedAttempts("user123"))
        assertEquals(5, lockoutManager.getRemainingAttempts("user123"))
    }
}
