package com.ahmad.jarvis.core.ai

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Stores API credentials encrypted with a key backed by Android Keystore.
 * Existing plaintext credentials are migrated on first successful access.
 */
class SecureApiKeyStore(context: Context) {
    private val securePrefs = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFS_NAME,
        MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun read(): String = securePrefs.getString(KEY_API_KEY, "").orEmpty()

    fun write(apiKey: String) {
        securePrefs.edit().putString(KEY_API_KEY, apiKey).apply()
    }

    fun clear() {
        securePrefs.edit().remove(KEY_API_KEY).apply()
    }

    /**
     * If a legacy plaintext value exists, copy it into encrypted preferences first,
     * then remove it from the old preferences only after the encrypted write returns.
     */
    fun migrateFrom(legacyPrefs: android.content.SharedPreferences): String {
        val encryptedExisting = read()
        if (encryptedExisting.isNotBlank()) {
            legacyPrefs.edit().remove(LEGACY_KEY).apply()
            return encryptedExisting
        }
        val legacyValue = legacyPrefs.getString(LEGACY_KEY, "").orEmpty()
        if (legacyValue.isNotBlank()) {
            write(legacyValue)
            val persisted = read()
            if (persisted == legacyValue) {
                legacyPrefs.edit().remove(LEGACY_KEY).apply()
            }
            return persisted
        }
        legacyPrefs.edit().remove(LEGACY_KEY).apply()
        return ""
    }

    companion object {
        private const val PREFS_NAME = "jarvis_secure_api"
        private const val KEY_API_KEY = "api_key"
        const val LEGACY_KEY = "key"
    }
}
