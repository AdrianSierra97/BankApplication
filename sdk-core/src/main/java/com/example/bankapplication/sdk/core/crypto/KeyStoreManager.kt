package com.example.bankapplication.sdk.core.crypto

public class KeyStoreManager(
    private val delegate: CryptoManager = KeyStoreCrypto()
) : CryptoManager {
    public override fun encrypt(data: ByteArray): EncryptedData = delegate.encrypt(data)
    public override fun decrypt(encryptedData: EncryptedData): ByteArray = delegate.decrypt(encryptedData)
}
