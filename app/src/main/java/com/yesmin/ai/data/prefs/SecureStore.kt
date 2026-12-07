package com.yesmin.ai.data.prefs

import android.content.Context
import android.content.SharedPreferences

class SecureStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("yesmin_prefs", Context.MODE_PRIVATE)

    var apiKey: String
        get() = prefs.getString(K_API, "") ?: ""
        set(v) { prefs.edit().putString(K_API, v.trim()).commit() }

    var memory: Boolean
        get() = prefs.getBoolean(K_MEMORY, true)
        set(v) { prefs.edit().putBoolean(K_MEMORY, v).commit() }

    var voiceReplies: Boolean
        get() = prefs.getBoolean(K_VOICE_REPLY, true)
        set(v) { prefs.edit().putBoolean(K_VOICE_REPLY, v).commit() }

    var speed: Float
        get() = prefs.getFloat(K_SPEED, 1.0f)
        set(v) { prefs.edit().putFloat(K_SPEED, v).commit() }

    var language: String
        get() = prefs.getString(K_LANG, "Roman Urdu") ?: "Roman Urdu"
        set(v) { prefs.edit().putString(K_LANG, v).commit() }

    var darkTheme: Boolean
        get() = prefs.getBoolean(K_DARK, true)
        set(v) { prefs.edit().putBoolean(K_DARK, v).commit() }

    companion object {
        private const val K_API = "api_key"
        private const val K_MEMORY = "memory"
        private const val K_VOICE_REPLY = "voice_reply"
        private const val K_SPEED = "speed"
        private const val K_LANG = "language"
        private const val K_DARK = "dark"
    }
}
