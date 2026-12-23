package com.example.bankapplication.sdk.account.service

import com.example.bankapplication.sdk.account.data.MockAccountDataSource
import com.example.bankapplication.sdk.account.parser.DelimitedTransactionParser
import com.example.bankapplication.sdk.core.model.AccountBalance
import com.example.bankapplication.sdk.core.model.AccountResult
import com.example.bankapplication.sdk.core.model.Transaction
import com.example.bankapplication.sdk.core.session.SessionGuard
import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

public class AccountServiceImpl(
    private val sessionManager: SessionManager = SessionManager.getInstance(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : AccountService {

    public override suspend fun getAccountBalance(): AccountResult<AccountBalance> = withContext(dispatcher) {
        val requestSession = sessionManager.getActiveSession()
            ?: return@withContext AccountResult.SessionExpired

        val balance = MockAccountDataSource.getBalanceForUser(requestSession.userId)
        val validatedBalance = SessionGuard.filterCrossSessionResponse(
            requestSession = requestSession,
            currentSession = sessionManager.getActiveSession(),
            responsePayload = balance
        ) ?: return@withContext AccountResult.SessionExpired

        return@withContext AccountResult.Success(validatedBalance)
    }

    public override suspend fun getTransactions(): AccountResult<List<Transaction>> = withContext(dispatcher) {
        val requestSession = sessionManager.getActiveSession()
            ?: return@withContext AccountResult.SessionExpired

        val rawPayload = MockAccountDataSource.getRawDelimitedTransactionsForUser(requestSession.userId)
        val parsedList = DelimitedTransactionParser.parsePayload(rawPayload)

        // Comparator: Sort by ISO 8601 date DESC -> ID DESC
        val sortedList = parsedList.sortedWith(
            compareByDescending<Transaction> { it.dateIso }
                .thenByDescending { it.id }
        )

        // Strict limit of 50 items
        val truncatedList = sortedList.take(MAX_TRANSACTIONS_LIMIT)
        val validatedList = SessionGuard.filterCrossSessionResponse(
            requestSession = requestSession,
            currentSession = sessionManager.getActiveSession(),
            responsePayload = truncatedList
        ) ?: return@withContext AccountResult.SessionExpired

        return@withContext AccountResult.Success(validatedList)
    }

    public companion object {
        public const val MAX_TRANSACTIONS_LIMIT: Int = 50
    }
}
