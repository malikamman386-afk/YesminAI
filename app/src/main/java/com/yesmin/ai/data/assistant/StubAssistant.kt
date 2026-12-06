package com.yesmin.ai.data.assistant

import kotlinx.coroutines.delay

class StubAssistant : AssistantEngine {

    override suspend fun reply(userText: String): String {
        delay(400)
        val t = userText.lowercase()
        return when {
            "kya kar" in t || "hello" in t || "salam" in t ->
                "Bas tumhara intezar kar rahi thi ❤️ Batao, aaj kya plan hai?"
            "gana" in t || "youtube" in t ->
                "Bilkul! Kaunsa gana sunna hai? 🎵 (YouTube control Phase 5 mein aayega)"
            else ->
                "Abhi main UI mode mein hoon. Phase 2 mein Gemini connect hogi, phir main asli jawab dungi 🌸"
        }
    }
}
