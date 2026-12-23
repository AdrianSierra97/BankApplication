package com.example.bankapplication.sdk.core.crypto

import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

public class KeyStoreCrypto(
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
    private val jvmFallback: CryptoManager = JvmCryptoManager()
) : CryptoManager {

    private val isAndroidKeyStoreAvailable: Boolean by lazy {
        try {
            val ks = KeyStore.getInstance(ANDROID_KEY_STORE)
            ks.load(null)
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun getOrCreateAndroidKeyStoreKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
            if (!keyStore.containsAlias(keyAlias)) {
                val keyGen = KeyGenerator.getInstance("AES", ANDROID_KEY_STORE)
                val builderClass = Class.forName("android.security.keystore.KeyGenParameterSpec\$Builder")
                val builderConstructor = builderClass.getConstructor(String::class.java, Int::class.javaPrimitiveType)
                // PURPOSE_ENCRYPT (1) | PURPOSE_DECRYPT (2) = 3
                val builder = builderConstructor.newInstance(keyAlias, 3)

                val setBlockModes = builderClass.getMethod("setBlockModes", Array<String>::class.java)
                setBlockModes.invoke(builder, arrayOf("GCM"))

                val setEncryptionPaddings = builderClass.getMethod("setEncryptionPaddings", Array<String>::class.java)
                setEncryptionPaddings.invoke(builder, arrayOf("NoPadding"))

                val setKeySize = builderClass.getMethod("setKeySize", Int::class.javaPrimitiveType)
                setKeySize.invoke(builder, 256)

                val buildMethod = builderClass.getMethod("build")
                val spec = buildMethod.invoke(builder)

                val initMethod = keyGen.javaClass.getMethod("init", java.security.spec.AlgorithmParameterSpec::class.java)
                initMethod.invoke(keyGen, spec)

                keyGen.generateKey()
            }
            keyStore.getKey(keyAlias, null) as? SecretKey
        } catch (_: Throwable) {
            null
        }
    }

    public override fun encrypt(data: ByteArray): EncryptedData {
        if (isAndroidKeyStoreAvailable) {
            val secretKey = getOrCreateAndroidKeyStoreKey()
            if (secretKey != null) {
                try {
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                    val iv = cipher.iv
                    val ciphertext = cipher.doFinal(data)
                    return EncryptedData(ciphertext = ciphertext, iv = iv)
                } catch (_: Throwable) {
                    // Fallback to JVM crypto
                }
            }
        }
        return jvmFallback.encrypt(data)
    }

    public override fun decrypt(encryptedData: EncryptedData): ByteArray {
        if (isAndroidKeyStoreAvailable) {
            val secretKey = getOrCreateAndroidKeyStoreKey()
            if (secretKey != null) {
                try {
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, encryptedData.iv)
                    cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
                    return cipher.doFinal(encryptedData.ciphertext)
                } catch (_: Throwable) {
                    // Fallback to JVM crypto
                }
            }
        }
        return jvmFallback.decrypt(encryptedData)
    }

    public companion object {
        public const val DEFAULT_KEY_ALIAS: String = "bank_sdk_core_key"
        private const val ANDROID_KEY_STORE: String = "AndroidKeyStore"
        private const val TRANSFORMATION: String = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS: Int = 128
    }
}
