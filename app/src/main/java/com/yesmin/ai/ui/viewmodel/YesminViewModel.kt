package com.yesmin.ai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.data.assistant.GeminiClient
import com.yesmin.ai.data.assistant.Turn
import com.yesmin.ai.data.model.ChatMessage
import com.yesmin.ai.data.prefs.SecureStore
import com.yesmin.ai.voice.Speaker
import com.yesmin.ai.voice.VoiceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class YesminViewModel(application: Application) : AndroidViewModel(application) {

    private val store = SecureStore(application)
    private val gemini = GeminiClient()
    private val voice = VoiceManager(application)
    private val speaker = Speaker(application)

    private var nextId = 1L

    private val _messages = MutableStateFlow(listOf(ChatMessage(0L, WELCOME, false)))
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _listening = MutableStateFlow(false)
    val listening: StateFlow<Boolean> = _listening.asStateFlow()

    val notice = MutableStateFlow<String?>(null)
    val testResult = MutableStateFlow<String?>(null)

    val apiKey = MutableStateFlow(store.apiKey)
    val geminiModel = MutableStateFlow(store.model)
    val memoryEnabled = MutableStateFlow(store.memory)
    val voiceReplies = MutableStateFlow(store.voiceReplies)
    val speechSpeed = MutableStateFlow(store.speed)
    val language = MutableStateFlow(store.language)
    val darkTheme = MutableStateFlow(store.darkTheme)

    val online: StateFlow<Boolean> = apiKey
        .map { it.isNotBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, apiKey.value.isNotBlank())

    init {
        // Settings ko turant save karta hai, har badlaav par
        viewModelScope.launch { apiKey.collect { store.apiKey = it } }
        viewModelScope.launch { geminiModel.collect { store.model = it } }
        viewModelScope.launch { memoryEnabled.collect { store.memory = it } }
        viewModelScope.launch { voiceReplies.collect { store.voiceReplies = it } }
        viewModelScope.launch { speechSpeed.collect { store.speed = it } }
        viewModelScope.launch { language.collect { store.language = it } }
        viewModelScope.launch { darkTheme.collect { store.darkTheme = it } }

        voice.onListening = { _listening.value = it }
        voice.onText = { send(it, fromVoice = true) }
        voice.onMessage = { notice.value = it }
    }

    fun send(text: String, fromVoice: Boolean = false) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        notice.value = null
        _messages.update { it + ChatMessage(nextId++, clean, true) }

        val key = apiKey.value.trim()
        if (key.isEmpty()) {
            addReply("Pehle Settings mein Gemini API key daalein, phir main jawab de paungi 🌸", fromVoice)
            return
        }

        val history = if (memoryEnabled.value) recentHistory() else emptyList()
        val model = geminiModel.value.trim().ifEmpty { "gemini-flash-latest" }

        // Khaali jawab ka slot pehle bana do, stream hote hi isi mein text bharega
        val replyId = nextId++
        _messages.update { it + ChatMessage(replyId, "", false) }
        _busy.value = true

        viewModelScope.launch {
            val result = gemini.stream(
                apiKey = key,
                model = model,
                history = history,
                userText = clean,
                systemPrompt = GeminiClient.PERSONA,
                onChunk = { piece -> appendToMessage(replyId, piece) }
            )
            _busy.value = false
            result.fold(
                onSuccess = { full ->
                    if (voiceReplies.value) {
                        speaker.setRate(speechSpeed.value)
                        speaker.speak(full)
                    }
                },
                onFailure = { err ->
                    setMessageText(replyId, "Oops, kuch masla aaya: ${err.message}")
                }
            )
        }
    }

    private fun appendToMessage(id: Long, piece: String) {
        _messages.update { list ->
            list.map { if (it.id == id) it.copy(text = it.text + piece) else it }
        }
    }

    private fun setMessageText(id: Long, text: String) {
        _messages.update { list ->
            list.map { if (it.id == id) it.copy(text = text) else it }
        }
    }

    private fun recentHistory(): List<Turn> =
        _messages.value
            .filter { it.text.isNotBlank() }
            .takeLast(20)
            .map { Turn(it.fromUser, it.text) }

    fun startVoice() {
        speaker.stop()
        voice.listen(langTag(language.value))
    }

    fun stopVoice() {
        voice.cancel()
    }

    fun testConnection() {
        val key = apiKey.value.trim()
        if (key.isEmpty()) {
            testResult.value = "API key khali hai"
            return
        }
        testResult.value = "Test ho raha hai…"
        val model = geminiModel.value.trim().ifEmpty { "gemini-flash-latest" }
        viewModelScope.launch {
            gemini.generate(
                apiKey = key,
                model = model,
                history = emptyList(),
                userText = "Sirf itna likho: theek hai",
                systemPrompt = "Very short answer.",
                maxTokens = 20
            ).fold(
                onSuccess = { testResult.value = "✅ Connection kaam kar raha hai: $it" },
                onFailure = { testResult.value = "❌ ${it.message}" }
            )
        }
    }

    fun showNotice(text: String) {
        notice.value = text
    }

    fun clearNotice() {
        notice.value = null
    }

    fun clearHistory() {
        _messages.value = listOf(ChatMessage(nextId++, "Chat saaf kar di gayi hai. Naya shuru karein? 💕", false))
    }

    private fun langTag(lang: String): String = when (lang) {
        "Urdu" -> "ur-PK"
        "English" -> "en-IN"
        else -> "hi-IN"
    }

    override fun onCleared() {
        voice.destroy()
        speaker.shutdown()
        super.onCleared()
    }

    companion object {
        const val WELCOME = "Assalam o Alaikum! Main Yesmin hoon ❤️ Batao, kya help chahiye?"
    }
}
