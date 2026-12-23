package com.example.bankapplication.sdk.core.model

public sealed class AccountResult<out T> {
    public data class Success<out T>(public val data: T) : AccountResult<T>()
    public data object SessionExpired : AccountResult<Nothing>()
    public data class Error(
        public val message: String? = null,
        public val cause: Throwable? = null
    ) : AccountResult<Nothing>()
}
