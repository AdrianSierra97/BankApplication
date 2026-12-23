package com.example.bankapplication.sdk.core.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

public class CryptoManagerTest {

    private val jvmCryptoManager: CryptoManager = JvmCryptoManager()
    private val keyStoreCryptoManager: CryptoManager = KeyStoreCrypto()
    private val keyStoreManager: CryptoManager = KeyStoreManager()
    private val aesGcmCrypto: CryptoManager = AesGcmCrypto()

    @Test
    public fun jvmCrypto_encryptAndDecrypt_returnsOriginalData() {
        val originalText = "Sensitive Bank Account Data 123456"
        val originalBytes = originalText.toByteArray(Charsets.UTF_8)

        val encryptedData = jvmCryptoManager.encrypt(originalBytes)

        assertNotNull(encryptedData.ciphertext)
        assertNotNull(encryptedData.iv)
        assertEquals(12, encryptedData.iv.size)
        assertFalse(originalBytes.contentEquals(encryptedData.ciphertext))

        val decryptedBytes = jvmCryptoManager.decrypt(encryptedData)
        assertArrayEquals(originalBytes, decryptedBytes)
        assertEquals(originalText, String(decryptedBytes, Charsets.UTF_8))
    }

    @Test
    public fun keyStoreCrypto_encryptAndDecrypt_withJvmFallback_returnsOriginalData() {
        val originalText = "Test Data for KeyStore/Fallback Crypto"
        val originalBytes = originalText.toByteArray(Charsets.UTF_8)

        val encryptedData = keyStoreCryptoManager.encrypt(originalBytes)

        assertNotNull(encryptedData.ciphertext)
        assertNotNull(encryptedData.iv)
        assertEquals(12, encryptedData.iv.size)

        val decryptedBytes = keyStoreCryptoManager.decrypt(encryptedData)
        assertArrayEquals(originalBytes, decryptedBytes)
        assertEquals(originalText, String(decryptedBytes, Charsets.UTF_8))
    }

    @Test
    public fun keyStoreManagerAndAesGcmCrypto_encryptAndDecrypt() {
        val data = "Bank Data".toByteArray(Charsets.UTF_8)

        val encrypted1 = keyStoreManager.encrypt(data)
        val decrypted1 = keyStoreManager.decrypt(encrypted1)
        assertArrayEquals(data, decrypted1)

        val encrypted2 = aesGcmCrypto.encrypt(data)
        val decrypted2 = aesGcmCrypto.decrypt(encrypted2)
        assertArrayEquals(data, decrypted2)
    }

    @Test(expected = Exception::class)
    public fun jvmCrypto_decryptWithTamperedCiphertext_throwsException() {
        val originalBytes = "Data to temper".toByteArray(Charsets.UTF_8)
        val encryptedData = jvmCryptoManager.encrypt(originalBytes)

        val tamperedCiphertext = encryptedData.ciphertext.copyOf()
        tamperedCiphertext[tamperedCiphertext.size - 1] = (tamperedCiphertext.last().toInt() xor 0xFF).toByte()

        val tamperedData = EncryptedData(ciphertext = tamperedCiphertext, iv = encryptedData.iv)
        jvmCryptoManager.decrypt(tamperedData)
    }

    @Test
    public fun encryptedData_equalsAndHashCode() {
        val bytes1 = byteArrayOf(1, 2, 3)
        val iv1 = byteArrayOf(4, 5, 6)

        val data1 = EncryptedData(bytes1, iv1)
        val data2 = EncryptedData(bytes1.copyOf(), iv1.copyOf())

        assertEquals(data1, data2)
        assertEquals(data1.hashCode(), data2.hashCode())
    }
}
