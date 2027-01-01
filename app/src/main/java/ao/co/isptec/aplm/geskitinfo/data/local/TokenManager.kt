package ao.co.isptec.aplm.geskitinfo.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties

class TokenManager(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    fun saveTokens(accessToken: String, refreshToken: String) {
        val encryptedAccess = encrypt(accessToken)
        val encryptedRefresh = encrypt(refreshToken)
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, encryptedAccess?.first)
            putString(KEY_ACCESS_IV, encryptedAccess?.second)
            putString(KEY_REFRESH_TOKEN, encryptedRefresh?.first)
            putString(KEY_REFRESH_IV, encryptedRefresh?.second)
            apply()
        }
    }

    fun getAccessToken(): String? {
        val cipherText = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val iv = prefs.getString(KEY_ACCESS_IV, null) ?: return null
        return decrypt(cipherText, iv)
    }

    fun getRefreshToken(): String? {
        val cipherText = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        val iv = prefs.getString(KEY_REFRESH_IV, null) ?: return null
        return decrypt(cipherText, iv)
    }

    fun clearTokens() {
        prefs.edit().apply {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_ACCESS_IV)
            remove(KEY_REFRESH_TOKEN)
            remove(KEY_REFRESH_IV)
            apply()
        }
    }

    fun getDeviceId(): String {
        var deviceId = prefs.getString(KEY_DEVICE_ID, null)
        if (deviceId.isNullOrBlank()) {
            deviceId = UUID.randomUUID().toString()
            prefs.edit().putString(KEY_DEVICE_ID, deviceId).apply()
        }
        return deviceId
    }

    private fun getOrCreateSecretKey(): SecretKey {
        if (keyStore.containsAlias(KEY_ALIAS)) {
            val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (entry != null) {
                return entry.secretKey
            }
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val parameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(parameterSpec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): Pair<String, String>? {
        return try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val encodedCipher = Base64.encodeToString(cipherText, Base64.NO_WRAP)
            val encodedIv = Base64.encodeToString(iv, Base64.NO_WRAP)
            Pair(encodedCipher, encodedIv)
        } catch (_: Exception) {
            null
        }
    }

    private fun decrypt(cipherTextBase64: String, ivBase64: String): String? {
        return try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val cipherBytes = Base64.decode(cipherTextBase64, Base64.NO_WRAP)
            val ivBytes = Base64.decode(ivBase64, Base64.NO_WRAP)
            val spec = GCMParameterSpec(128, ivBytes)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            val decryptedBytes = cipher.doFinal(cipherBytes)
            String(decryptedBytes, StandardCharsets.UTF_8)
        } catch (_: Exception) {
            // Em caso de erro de desencriptação ou chave invalidada, limpar tokens corrompidos
            clearTokens()
            null
        }
    }

    companion object {
        private const val PREF_NAME = "secure_auth_prefs"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "GesKitInfoAuthKey"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_ACCESS_IV = "access_iv"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_REFRESH_IV = "refresh_iv"
        private const val KEY_DEVICE_ID = "device_id"
    }
}
