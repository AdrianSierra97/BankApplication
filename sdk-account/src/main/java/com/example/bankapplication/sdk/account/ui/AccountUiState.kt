package com.example.bankapplication.sdk.account.ui

import com.example.bankapplication.sdk.core.model.AccountBalance
import com.example.bankapplication.sdk.core.model.Transaction

public data class AccountUiState(
    public val isLoading: Boolean = false,
    public val balance: AccountBalance? = null,
    public val transactions: List<Transaction> = emptyList(),
    public val isSessionExpired: Boolean = false,
    public val errorMessage: String? = null
)
