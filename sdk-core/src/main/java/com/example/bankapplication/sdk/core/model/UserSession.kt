package com.example.bankapplication.sdk.core.model

public data class UserSession(
    public val userId: String,
    public val sessionId: String,
    public val timestamp: Long
)
