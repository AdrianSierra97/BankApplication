package com.example.bankapplication.sdk.auth.ui

import com.example.bankapplication.sdk.core.model.UserSession

public data class LoginUiState(
    public val usernameInput: String = "",
    public val passwordInput: String = "",
    public val isLoading: Boolean = false,
    public val errorMessage: String? = null,
    public val isLockedOut: Boolean = false,
    public val remainingAttempts: Int = 5,
    public val session: UserSession? = null
)
