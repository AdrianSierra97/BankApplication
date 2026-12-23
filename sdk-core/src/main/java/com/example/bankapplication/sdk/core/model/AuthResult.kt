package com.example.bankapplication.sdk.core.model

public sealed class AuthResult {
    public data class Success(public val session: UserSession) : AuthResult()
    public data object InvalidCredentials : AuthResult()
    public data object AccountLocked : AuthResult()
    public data class Error(
        public val message: String? = null,
        public val cause: Throwable? = null
    ) : AuthResult()
}
