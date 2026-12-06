package com.yesmin.ai.data.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureStore(context: Context) {

    private val prefs: SharedPreferences = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "yesmin_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        context.getSharedPreferences("yesmin_fallback_prefs", Context.MODE_PRIVATE)
    }

    var apiKey: String
        get() = prefs.getString(K_API, "") ?: ""
        set(v) { prefs.edit().putString(K_API, v).apply() }

    var model: String
        get() = prefs.getString(K_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
        set(v) { prefs.edit().putString(K_MODEL, v).apply() }

    var memory: Boolean
        get() = prefs.getBoolean(K_MEMORY, true)
        set(v) { prefs.edit().putBoolean(K_MEMORY, v).apply() }

    var voiceReplies: Boolean
        get() = prefs.getBoolean(K_VOICE_REPLY, true)
        set(v) { prefs.edit().putBoolean(K_VOICE_REPLY, v).apply() }

    var speed: Float
        get() = prefs.getFloat(K_SPEED, 1.0f)
        set(v) { prefs.edit().putFloat(K_SPEED, v).apply() }

    var language: String
        get() = prefs.getString(K_LANG, "Roman Urdu") ?: "Roman Urdu"
        set(v) { prefs.edit().putString(K_LANG, v).apply() }

    var darkTheme: Boolean
        get() = prefs.getBoolean(K_DARK, true)
        set(v) { prefs.edit().putBoolean(K_DARK, v).apply() }

    companion object {
        private const val K_API = "api_key"
        private const val K_MODEL = "model"
        private const val K_MEMORY = "memory"
        private const val K_VOICE_REPLY = "voice_reply"
        private const val K_SPEED = "speed"
        private const val K_LANG = "language"
        private const val K_DARK = "dark"
        const val DEFAULT_MODEL = "gemini-4-carbon"
    }
}
