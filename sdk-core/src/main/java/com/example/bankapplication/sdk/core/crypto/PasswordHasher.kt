package com.example.bankapplication.sdk.core.crypto

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

public data class HashedPassword(
    public val hash: String,
    public val salt: String,
    public val iterations: Int = PasswordHasher.DEFAULT_ITERATIONS
)

public object PasswordHasher {

    public const val DEFAULT_ITERATIONS: Int = 10_000
    public const val SALT_LENGTH_BYTES: Int = 16
    public const val KEY_LENGTH_BITS: Int = 256
    private const val ALGORITHM: String = "PBKDF2WithHmacSHA256"

    private val secureRandom: SecureRandom = SecureRandom()

    public fun hashPassword(
        password: String,
        iterations: Int = DEFAULT_ITERATIONS
    ): HashedPassword {
        require(password.isNotEmpty()) { "Password cannot be empty" }
        require(iterations >= DEFAULT_ITERATIONS) { "Iterations must be at least $DEFAULT_ITERATIONS" }

        val salt = ByteArray(SALT_LENGTH_BYTES)
        secureRandom.nextBytes(salt)

        val hashBytes = pbkdf2(password, salt, iterations)
        val hashBase64 = Base64.getEncoder().encodeToString(hashBytes)
        val saltBase64 = Base64.getEncoder().encodeToString(salt)

        return HashedPassword(
            hash = hashBase64,
            salt = saltBase64,
            iterations = iterations
        )
    }

    public fun hashPasswordWithSalt(
        password: String,
        salt: ByteArray,
        iterations: Int = DEFAULT_ITERATIONS
    ): HashedPassword {
        require(password.isNotEmpty()) { "Password cannot be empty" }
        require(salt.size >= SALT_LENGTH_BYTES) { "Salt must be at least $SALT_LENGTH_BYTES bytes" }
        require(iterations >= DEFAULT_ITERATIONS) { "Iterations must be at least $DEFAULT_ITERATIONS" }

        val hashBytes = pbkdf2(password, salt, iterations)
        val hashBase64 = Base64.getEncoder().encodeToString(hashBytes)
        val saltBase64 = Base64.getEncoder().encodeToString(salt)

        return HashedPassword(
            hash = hashBase64,
            salt = saltBase64,
            iterations = iterations
        )
    }

    public fun verifyPassword(
        password: String,
        hashedPassword: HashedPassword
    ): Boolean {
        return verifyPassword(
            password = password,
            storedHash = hashedPassword.hash,
            storedSalt = hashedPassword.salt,
            iterations = hashedPassword.iterations
        )
    }

    public fun verifyPassword(
        password: String,
        storedHash: String,
        storedSalt: String,
        iterations: Int = DEFAULT_ITERATIONS
    ): Boolean {
        if (password.isEmpty() || storedHash.isEmpty() || storedSalt.isEmpty()) {
            return false
        }

        return try {
            val saltBytes = Base64.getDecoder().decode(storedSalt)
            val expectedHashBytes = Base64.getDecoder().decode(storedHash)
            val actualHashBytes = pbkdf2(password, saltBytes, iterations)

            MessageDigest.isEqual(expectedHashBytes, actualHashBytes)
        } catch (_: Exception) {
            false
        }
    }

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }
}
