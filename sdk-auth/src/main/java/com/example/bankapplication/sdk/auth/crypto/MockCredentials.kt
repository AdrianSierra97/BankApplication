package com.example.bankapplication.sdk.auth.crypto

import com.example.bankapplication.sdk.core.crypto.HashedPassword
import com.example.bankapplication.sdk.core.crypto.PasswordHasher
import java.util.Base64

public data class UserCredential(
    public val userId: String,
    public val username: String,
    public val hashedPassword: HashedPassword
)

public object MockCredentials {

    public const val DEFAULT_SALT_BASE64: String = "c2FsdDFzYWx0MXNhbHQxMg=="

    private val credentialsMap: MutableMap<String, UserCredential> = mutableMapOf()

    init {
        initDefaultUsers()
    }

    private fun initDefaultUsers() {
        val saltBytes = Base64.getDecoder().decode(DEFAULT_SALT_BASE64)

        // Usuario 1: user123 / SecurePass123!
        val hashed1 = PasswordHasher.hashPasswordWithSalt(
            password = "SecurePass123!",
            salt = saltBytes,
            iterations = PasswordHasher.DEFAULT_ITERATIONS
        )
        credentialsMap["user123"] = UserCredential(
            userId = "usr_user123",
            username = "user123",
            hashedPassword = hashed1
        )

        // Usuario 2: user456 / SecurePass456!
        val hashed2 = PasswordHasher.hashPasswordWithSalt(
            password = "SecurePass456!",
            salt = saltBytes,
            iterations = PasswordHasher.DEFAULT_ITERATIONS
        )
        credentialsMap["user456"] = UserCredential(
            userId = "usr_user456",
            username = "user456",
            hashedPassword = hashed2
        )
    }

    public fun findByUsername(username: String): UserCredential? {
        return credentialsMap[username]
    }

    public fun registerMockUser(
        username: String,
        userId: String,
        hashedPassword: HashedPassword
    ) {
        credentialsMap[username] = UserCredential(
            userId = userId,
            username = username,
            hashedPassword = hashedPassword
        )
    }

    public fun clear() {
        credentialsMap.clear()
        initDefaultUsers()
    }
}
