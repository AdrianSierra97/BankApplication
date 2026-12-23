package com.example.bankapplication.sdk.account.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankapplication.sdk.account.service.AccountService
import com.example.bankapplication.sdk.account.service.AccountServiceImpl
import com.example.bankapplication.sdk.core.model.AccountResult
import com.example.bankapplication.sdk.core.session.SessionGuard
import com.example.bankapplication.sdk.core.session.SessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

public class AccountViewModel(
    private val accountService: AccountService = AccountServiceImpl(),
    private val sessionManager: SessionManager = SessionManager.getInstance()
) : ViewModel() {

    private val _uiState: MutableStateFlow<AccountUiState> = MutableStateFlow(AccountUiState())
    public val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            sessionManager.currentSession.collect { session ->
                loadJob?.cancel()
                if (session != null) {
                    _uiState.value = AccountUiState(isLoading = true)
                    loadAccountData()
                } else {
                    _uiState.value = AccountUiState()
                }
            }
        }
    }

    public fun loadAccountData() {
        loadJob?.cancel()
        val requestSession = sessionManager.getActiveSession()
        if (requestSession == null) {
            _uiState.value = AccountUiState(
                isLoading = false,
                isSessionExpired = true,
                errorMessage = "Sesión expirada. Por favor inicie sesión nuevamente."
            )
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, isSessionExpired = false) }

        loadJob = viewModelScope.launch {
            val balanceResult = accountService.getAccountBalance()
            val transactionsResult = accountService.getTransactions()

            if (!SessionGuard.isSessionValid(requestSession, sessionManager.getActiveSession())) {
                return@launch
            }

            if (balanceResult is AccountResult.SessionExpired || transactionsResult is AccountResult.SessionExpired) {
                _uiState.value = AccountUiState(
                    isLoading = false,
                    isSessionExpired = true,
                    errorMessage = "Sesión expirada. Por favor inicie sesión nuevamente."
                )
                return@launch
            }

            val balanceData = (balanceResult as? AccountResult.Success)?.data
            val transactionsData = (transactionsResult as? AccountResult.Success)?.data ?: emptyList()

            val errorMsg = (balanceResult as? AccountResult.Error)?.message
                ?: (transactionsResult as? AccountResult.Error)?.message

            _uiState.value = AccountUiState(
                isLoading = false,
                balance = balanceData,
                transactions = transactionsData,
                errorMessage = errorMsg
            )
        }
    }
}
