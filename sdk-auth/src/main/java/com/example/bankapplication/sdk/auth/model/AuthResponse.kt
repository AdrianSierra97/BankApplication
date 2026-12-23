package com.example.bankapplication.sdk.auth.model

import com.example.bankapplication.sdk.core.model.UserSession

public data class AuthResponse(
    public val userId: String,
    public val sessionId: String,
    public val authToken: String,
    public val session: UserSession
)
