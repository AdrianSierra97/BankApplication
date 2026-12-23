package com.example.bankapplication.sdk.account

import com.example.bankapplication.sdk.account.service.AccountService
import com.example.bankapplication.sdk.account.service.AccountServiceImpl
import com.example.bankapplication.sdk.core.CoreSdk
import com.example.bankapplication.sdk.core.model.AccountBalance
import com.example.bankapplication.sdk.core.model.AccountResult
import com.example.bankapplication.sdk.core.model.Transaction

public class AccountSdk(
    public val coreSdk: CoreSdk = CoreSdk(),
    public val accountService: AccountService = AccountServiceImpl()
) {
    public suspend fun getAccountBalance(): AccountResult<AccountBalance> {
        return accountService.getAccountBalance()
    }

    public suspend fun getTransactions(): AccountResult<List<Transaction>> {
        return accountService.getTransactions()
    }

    public fun getSdkVersion(): String {
        return coreSdk.getVersion()
    }
}
