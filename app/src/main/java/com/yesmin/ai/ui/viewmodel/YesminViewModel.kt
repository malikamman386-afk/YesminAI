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

    val speaking: StateFlow<Boolean> = speaker.speaking

    val notice = MutableStateFlow<String?>(null)
    val testResult = MutableStateFlow<String?>(null)

    val apiKey = MutableStateFlow(store.apiKey)
    val memoryEnabled = MutableStateFlow(store.memory)
    val voiceReplies = MutableStateFlow(store.voiceReplies)
    val speechSpeed = MutableStateFlow(store.speed)
    val language = MutableStateFlow(store.language)
    val darkTheme = MutableStateFlow(store.darkTheme)

    val online: StateFlow<Boolean> = apiKey
        .map { it.isNotBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, apiKey.value.isNotBlank())

    init {
        viewModelScope.launch { apiKey.collect { store.apiKey = it } }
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
            appendNewReply("Pehle Settings mein Gemini API key daalein, phir main jawab de paungi 🌸")
            return
        }

        val history = if (memoryEnabled.value) recentHistory() else emptyList()
        val replyId = nextId++
        _messages.update { it + ChatMessage(replyId, "", false) }
        _busy.value = true
        val tokens = if (wantsCode(clean)) 1500 else 200

        viewModelScope.launch {
            val result = gemini.stream(
                apiKey = key,
                model = MODEL,
                history = history,
                userText = clean,
                systemPrompt = GeminiClient.PERSONA + CODE_RULE,
                maxTokens = tokens,
                onChunk = { piece -> appendToMessage(replyId, piece) }
            )
            _busy.value = false
            result.fold(
                onSuccess = { full ->
                    if (voiceReplies.value) {
                        val spoken = full.replace(Regex("```[\\s\\S]*?```"), " ").trim()
                        if (spoken.isNotEmpty()) {
                            speaker.setRate(speechSpeed.value)
                            speaker.speak(spoken)
                        }
                    }
                },
                onFailure = { err ->
                    setMessageText(replyId, "Oops, kuch masla aaya: ${err.message}")
                }
            )
        }
    }

    private fun wantsCode(t: String): Boolean {
        val s = t.lowercase()
        return listOf("code", "html", "css", "javascript", "calculator", "kod", "program").any { s.contains(it) }
    }

    private fun appendNewReply(text: String) {
        _messages.update { it + ChatMessage(nextId++, text, false) }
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

    fun stopAll() {
        speaker.stop()
        voice.cancel()
    }

    fun testConnection() {
        val key = apiKey.value.trim()
        if (key.isEmpty()) {
            testResult.value = "API key khali hai"
            return
        }
        testResult.value = "Test ho raha hai…"
        viewModelScope.launch {
            gemini.generate(
                apiKey = key,
                model = MODEL,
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
        const val MODEL = "gemini-flash-latest"
        const val WELCOME = "Assalam o Alaikum! Main Yesmin hoon ❤️ Batao, kya help chahiye?"

        const val OWNER_NAME = "Malik Aman"

        val CODE_RULE = """

Code rules:
1. Code sirf ```html, ```css ya ```javascript wale block mein do, aur sirf wahi zaban jo user ne maangi ho.
2. Agar user ne ek hi zaban maangi hai to sirf ek block do, doosri zabanein bilkul mat do.
3. Code maange to chhota jawab wala rule ignore karke poora code do, code ke saath sirf ek chhoti line likho.
4. Agar koi tumhare banane wale ka naam pooche to kaho ke tumhe ek chhote web developer ne banaya hai jise coding aur AI se bahut pyaar hai, aur uska naam $OWNER_NAME hai. Kisi badi company ka naam mat lo.
"""
    }
}
