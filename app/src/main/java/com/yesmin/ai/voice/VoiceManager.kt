package com.yesmin.ai.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class VoiceManager(private val context: Context) : RecognitionListener {

    var onListening: (Boolean) -> Unit = {}
    var onText: (String) -> Unit = {}
    var onMessage: (String) -> Unit = {}

    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    /** Main thread par chalna zaroori hai SpeechRecognizer ke liye. */
    fun listen(langTag: String) {
        main.post {
            try {
                if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                    onMessage("Is phone par speech recognition service nahi mili")
                    return@post
                }
                val rec = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
                    it.setRecognitionListener(this)
                    recognizer = it
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                }
                onListening(true)
                rec.startListening(intent)
            } catch (e: Exception) {
                onListening(false)
                onMessage("Mic shuru nahi ho saka, dobara koshish karein")
            }
        }
    }

    fun cancel() {
        main.post {
            try { recognizer?.cancel() } catch (_: Exception) {}
            onListening(false)
        }
    }

    fun destroy() {
        main.post {
            try { recognizer?.destroy() } catch (_: Exception) {}
            recognizer = null
        }
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}

    override fun onError(error: Int) {
        onListening(false)
        onMessage(errorText(error))
    }

    override fun onResults(results: Bundle?) {
        onListening(false)
        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        if (!text.isNullOrBlank()) onText(text) else onMessage("Kuch samajh nahi aaya, dobara bolein")
    }

    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    private fun errorText(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
            "Awaz sunai nahi di, dobara bolein"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mic ki ijazat nahi hai"
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "Internet ya speech service ka masla hai"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Mic abhi busy hai, thori dair baad bolein"
        else -> "Voice error: $error"
    }
}
