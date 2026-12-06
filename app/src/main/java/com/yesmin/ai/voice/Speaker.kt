package com.yesmin.ai.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class Speaker(context: Context) {

    private var ready = false
    private var pending: String? = null
    private var rate = 1.0f

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            configure()
            pending?.let { speakNow(it) }
            pending = null
        }
    }

    private fun configure() {
        val locales = listOf(Locale("en", "IN"), Locale("hi", "IN"), Locale.US)
        for (loc in locales) {
            if (tts.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE) {
                tts.language = loc
                break
            }
        }
        tts.setPitch(1.15f)
        tts.voices
            ?.firstOrNull { it.name.contains("female", ignoreCase = true) && !it.isNetworkConnectionRequired }
            ?.let { tts.voice = it }
    }

    fun setRate(value: Float) {
        rate = value
    }

    fun speak(text: String) {
        val clean = text.replace(Regex("[\\p{So}\\p{Cs}]+"), "").trim()
        if (clean.isEmpty()) return
        if (!ready) {
            pending = clean
            return
        }
        speakNow(clean)
    }

    private fun speakNow(text: String) {
        tts.setSpeechRate(rate)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "yesmin-reply")
    }

    fun stop() {
        tts.stop()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
