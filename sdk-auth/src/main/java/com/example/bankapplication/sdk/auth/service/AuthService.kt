package com.example.bankapplication.sdk.auth.service

import com.example.bankapplication.sdk.auth.model.AuthResponse
import com.example.bankapplication.sdk.core.model.AuthResult
import com.example.bankapplication.sdk.core.model.UserSession

public interface AuthService {
    public suspend fun authenticate(username: String, password: String): AuthResult
    public fun getCurrentResponse(): AuthResponse?
    public fun getAuthToken(): String?
    public fun getCurrentSession(): UserSession?
    public fun logout()
}
