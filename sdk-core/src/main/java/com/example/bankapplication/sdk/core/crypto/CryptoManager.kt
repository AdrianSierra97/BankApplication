package com.example.bankapplication.sdk.core.crypto

public interface CryptoManager {
    public fun encrypt(data: ByteArray): EncryptedData
    public fun decrypt(encryptedData: EncryptedData): ByteArray
}
