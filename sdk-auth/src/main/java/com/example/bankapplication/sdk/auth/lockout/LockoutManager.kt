package com.example.bankapplication.sdk.auth.lockout

import com.example.bankapplication.sdk.core.crypto.CryptoManager
import com.example.bankapplication.sdk.core.crypto.EncryptedData
import com.example.bankapplication.sdk.core.crypto.JvmCryptoManager
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentHashMap

public class LockoutManager(
    private val cryptoManager: CryptoManager = JvmCryptoManager(),
    public val maxAttempts: Int = MAX_ATTEMPTS
) {
    private val encryptedAttemptsMap: ConcurrentHashMap<String, EncryptedData> = ConcurrentHashMap()

    public fun isLocked(username: String): Boolean {
        require(username.isNotBlank()) { "Username cannot be blank" }
        return getFailedAttempts(username) >= maxAttempts
    }

    public fun recordFailedAttempt(username: String): Int {
        require(username.isNotBlank()) { "Username cannot be blank" }
        val currentAttempts = getFailedAttempts(username)
        val newAttempts = currentAttempts + 1
        saveFailedAttempts(username, newAttempts)
        return newAttempts
    }

    public fun getFailedAttempts(username: String): Int {
        require(username.isNotBlank()) { "Username cannot be blank" }
        val encryptedData = encryptedAttemptsMap[username] ?: return 0
        return try {
            val decryptedBytes = cryptoManager.decrypt(encryptedData)
            ByteBuffer.wrap(decryptedBytes).int
        } catch (_: Exception) {
            0
        }
    }

    public fun getRemainingAttempts(username: String): Int {
        val failed = getFailedAttempts(username)
        return (maxAttempts - failed).coerceAtLeast(0)
    }

    public fun resetAttempts(username: String) {
        require(username.isNotBlank()) { "Username cannot be blank" }
        saveFailedAttempts(username, 0)
    }

    public fun unlock(username: String) {
        resetAttempts(username)
    }

    public fun clearAll() {
        encryptedAttemptsMap.clear()
    }

    private fun saveFailedAttempts(username: String, count: Int) {
        val buffer = ByteBuffer.allocate(Int.SIZE_BYTES).putInt(count)
        val encryptedData = cryptoManager.encrypt(buffer.array())
        encryptedAttemptsMap[username] = encryptedData
    }

    public companion object {
        public const val MAX_ATTEMPTS: Int = 5
    }
}
