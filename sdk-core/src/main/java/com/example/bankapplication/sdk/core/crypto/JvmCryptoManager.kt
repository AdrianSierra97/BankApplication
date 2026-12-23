package com.example.bankapplication.sdk.core.crypto

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

public class JvmCryptoManager(
    private val secretKey: SecretKey = generateSecretKey()
) : CryptoManager {

    public override fun encrypt(data: ByteArray): EncryptedData {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = ByteArray(GCM_IV_LENGTH_BYTES)
        SECURE_RANDOM.nextBytes(iv)
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec)
        val ciphertext = cipher.doFinal(data)
        return EncryptedData(ciphertext = ciphertext, iv = iv)
    }

    public override fun decrypt(encryptedData: EncryptedData): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, encryptedData.iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)
        return cipher.doFinal(encryptedData.ciphertext)
    }

    public companion object {
        private const val TRANSFORMATION: String = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS: Int = 128
        private const val GCM_IV_LENGTH_BYTES: Int = 12
        private val SECURE_RANDOM: SecureRandom = SecureRandom()

        public fun generateSecretKey(): SecretKey {
            val keyGen = KeyGenerator.getInstance("AES")
            keyGen.init(256)
            return keyGen.generateKey()
        }
    }
}
