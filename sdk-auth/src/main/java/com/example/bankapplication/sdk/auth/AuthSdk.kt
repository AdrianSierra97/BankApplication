package com.example.bankapplication.sdk.auth

import com.example.bankapplication.sdk.auth.service.AuthService
import com.example.bankapplication.sdk.auth.service.AuthServiceImpl
import com.example.bankapplication.sdk.core.CoreSdk

public class AuthSdk(
    public val coreSdk: CoreSdk = CoreSdk(),
    public val authService: AuthService = AuthServiceImpl()
) {
    public fun isAuthenticated(): Boolean {
        return authService.getCurrentSession() != null
    }

    public fun getSdkVersion(): String {
        return coreSdk.getVersion()
    }
}
