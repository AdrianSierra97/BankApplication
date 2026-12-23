package com.example.bankapplication.sdk.account.service

import com.example.bankapplication.sdk.core.model.AccountResult
import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
public class AccountServiceImplTest {

    private lateinit var sessionManager: SessionManager
    private lateinit var accountService: AccountServiceImpl

    @Before
    public fun setUp() {
        sessionManager = SessionManager()
        sessionManager.clearSession()
        accountService = AccountServiceImpl(sessionManager = sessionManager)
    }

    @Test
    public fun getAccountBalance_noSession_returnsSessionExpired() = runTest {
        val result = accountService.getAccountBalance()
        assertTrue(result is AccountResult.SessionExpired)
    }

    @Test
    public fun getAccountBalance_activeSession_returnsSuccessWithBalance() = runTest {
        sessionManager.startSession("usr_user123", "sess_abc")

        val result = accountService.getAccountBalance()
        assertTrue(result is AccountResult.Success)

        val balance = (result as AccountResult.Success).data
        assertEquals(1_543_250L, balance.balanceInCents)
        assertEquals("USD", balance.currency)
    }

    @Test
    public fun getAccountBalance_secondUser_returnsCorrectBalanceAndCurrency() = runTest {
        sessionManager.startSession("usr_user456", "sess_def")

        val result = accountService.getAccountBalance()
        assertTrue(result is AccountResult.Success)

        val balance = (result as AccountResult.Success).data
        assertEquals(825_075L, balance.balanceInCents)
        assertEquals("EUR", balance.currency)
    }

    @Test
    public fun getTransactions_noSession_returnsSessionExpired() = runTest {
        val result = accountService.getTransactions()
        assertTrue(result is AccountResult.SessionExpired)
    }

    @Test
    public fun getTransactions_activeSession_sortsIsoDateDescAndIdDescAndTruncatesTo50() = runTest {
        sessionManager.startSession("usr_user123", "sess_abc")

        val result = accountService.getTransactions()
        assertTrue(result is AccountResult.Success)

        val transactions = (result as AccountResult.Success).data

        // Verify strict limit of 50 items maximum
        assertEquals(50, transactions.size)

        // Verify sorting (dateIso DESC -> id DESC)
        for (i in 0 until transactions.size - 1) {
            val current = transactions[i]
            val next = transactions[i + 1]

            val dateCompare = current.dateIso.compareTo(next.dateIso)
            if (dateCompare == 0) {
                assertTrue(current.id >= next.id)
            } else {
                assertTrue(dateCompare > 0)
            }
        }
    }
}
