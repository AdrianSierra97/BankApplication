package com.example.bankapplication.sdk.account.ui

import com.example.bankapplication.sdk.account.service.AccountServiceImpl
import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
public class AccountViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var sessionManager: SessionManager
    private lateinit var viewModel: AccountViewModel

    @Before
    public fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionManager = SessionManager()
        sessionManager.clearSession()
        viewModel = AccountViewModel(
            accountService = AccountServiceImpl(
                sessionManager = sessionManager,
                dispatcher = testDispatcher
            ),
            sessionManager = sessionManager
        )
    }

    @After
    public fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    public fun sessionStateChanges_updatesAccountUiStateForCorrectUser() = runTest {
        // User 1 logs in
        sessionManager.startSession("usr_user123", "sess_1")
        testScheduler.advanceUntilIdle()
        val state1 = viewModel.uiState.value

        assertEquals(1_543_250L, state1.balance?.balanceInCents)
        assertEquals("USD", state1.balance?.currency)

        // Switch to User 2
        sessionManager.startSession("usr_user456", "sess_2")
        testScheduler.advanceUntilIdle()
        val state2 = viewModel.uiState.value

        assertEquals(825_075L, state2.balance?.balanceInCents)
        assertEquals("EUR", state2.balance?.currency)
        assertEquals(30, state2.transactions.size)

        // Logout
        sessionManager.clearSession()
        testScheduler.advanceUntilIdle()
        val state3 = viewModel.uiState.value

        assertNull(state3.balance)
        assertTrue(state3.transactions.isEmpty())
    }

    @Test
    public fun loginUser456_logout_loginUser123_showsOnlyUser123Data() = runTest {
        sessionManager.startSession("usr_user456", "sess_456")
        testScheduler.advanceUntilIdle()
        val state456 = viewModel.uiState.value
        assertEquals(825_075L, state456.balance?.balanceInCents)
        assertEquals("EUR", state456.balance?.currency)
        assertTrue(state456.transactions.all { it.currency == "EUR" })

        sessionManager.clearSession()
        testScheduler.advanceUntilIdle()
        assertNull(viewModel.uiState.value.balance)
        assertTrue(viewModel.uiState.value.transactions.isEmpty())

        sessionManager.startSession("usr_user123", "sess_123")
        testScheduler.advanceUntilIdle()
        val state123 = viewModel.uiState.value
        assertEquals(1_543_250L, state123.balance?.balanceInCents)
        assertEquals("USD", state123.balance?.currency)
        assertEquals(50, state123.transactions.size)
        assertTrue(state123.transactions.all { it.currency == "USD" })
    }
}
