package com.yesmin.ai.data.assistant

/**
 * Abstraction over the AI brain.
 * Phase 1: StubAssistant (offline, canned replies).
 * Phase 2: GeminiAssistant will implement this interface.
 */
interface AssistantEngine {
    suspend fun reply(userText: String): String
}
