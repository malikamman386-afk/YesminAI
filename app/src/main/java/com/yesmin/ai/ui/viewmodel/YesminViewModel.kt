package com.yesmin.ai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yesmin.ai.data.assistant.AssistantEngine
import com.yesmin.ai.data.assistant.StubAssistant
import com.yesmin.ai.data.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class YesminViewModel : ViewModel() {

    private val assistant: AssistantEngine = StubAssistant()
    private var nextId = 1L

    private val _messages = MutableStateFlow(
        listOf(ChatMessage(0L, "Assalam o Alaikum! Main Yesmin hoon ❤️ Batao, kya help chahiye?", false))
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    // ---- Settings state (Phase 1: in-memory; Phase 2 moves API key to encrypted storage) ----
    val darkTheme = MutableStateFlow(true)
    val apiKey = MutableStateFlow("")
    val geminiModel = MutableStateFlow("gemini-1.5-flash")
    val memoryEnabled = MutableStateFlow(true)
    val speechSpeed = MutableStateFlow(1.0f)
    val language = MutableStateFlow("Roman Urdu")

    val online: StateFlow<Boolean> = apiKey
        .map { it.isNotBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Short status/info message shown in the UI (e.g. "Phase 3 mein aayega"). */
    val notice = MutableStateFlow<String?>(null)

    fun send(text: String) {
        if (text.isBlank()) return
        _messages.update { it + ChatMessage(nextId++, text, true) }
        viewModelScope.launch {
            val reply = assistant.reply(text)
            _messages.update { it + ChatMessage(nextId++, reply, false) }
        }
    }

    fun clearNotice() {
        notice.value = null
    }

    fun showNotice(text: String) {
        notice.value = text
    }

    fun clearHistory() {
        _messages.value = listOf(
            ChatMessage(nextId++, "Chat saaf kar di gayi hai. Naya shuru karein? 💕", false)
        )
    }
}
