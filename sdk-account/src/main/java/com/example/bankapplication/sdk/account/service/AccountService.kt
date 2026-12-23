package com.example.bankapplication.sdk.account.service

import com.example.bankapplication.sdk.core.model.AccountBalance
import com.example.bankapplication.sdk.core.model.AccountResult
import com.example.bankapplication.sdk.core.model.Transaction

public interface AccountService {
    public suspend fun getAccountBalance(): AccountResult<AccountBalance>
    public suspend fun getTransactions(): AccountResult<List<Transaction>>
}
