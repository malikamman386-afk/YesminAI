package com.yesmin.ai.data.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

data class Turn(val fromUser: Boolean, val text: String)

class GeminiClient {

    private val fallbackModels = listOf("gemini-flash-latest", "gemini-2.5-flash")

    /**
     * Jawab stream karta hai. Agar server 503 (busy) de, to khud dobara koshish karta hai.
     */
    suspend fun stream(
        apiKey: String,
        model: String,
        history: List<Turn>,
        userText: String,
        systemPrompt: String,
        maxTokens: Int = 200,
        onChunk: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            var lastError: Exception? = null
            val candidates = (listOf(model) + fallbackModels).distinct()
            for (m in candidates) {
                for (attempt in 1..3) {
                    try {
                        return@runCatching streamOnce(apiKey, m, history, userText, systemPrompt, maxTokens, onChunk)
                    } catch (e: BusyException) {
                        lastError = e
                        delay(1500L * attempt)
                    } catch (e: Exception) {
                        throw e
                    }
                }
            }
            throw lastError ?: IllegalStateException("Model abhi busy hai, thori dair baad koshish karein")
        }
    }

    /** Test Connection ke liye, chhota non-stream jaisa call. */
    suspend fun generate(
        apiKey: String,
        model: String,
        history: List<Turn>,
        userText: String,
        systemPrompt: String,
        maxTokens: Int = 200
    ): Result<String> = stream(apiKey, model, history, userText, systemPrompt, maxTokens) { }

    private class BusyException(message: String) : Exception(message)

    private fun streamOnce(
        apiKey: String,
        model: String,
        history: List<Turn>,
        userText: String,
        systemPrompt: String,
        maxTokens: Int,
        onChunk: (String) -> Unit
    ): String {
        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse"
        )
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20_000
            conn.readTimeout = 90_000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("x-goog-api-key", apiKey)

            val body = buildBody(history, userText, systemPrompt, maxTokens).toString()
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code == 503 || code == 429) {
                throw BusyException("Model abhi busy hai")
            }
            if (code !in 200..299) {
                val raw = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                throw IllegalStateException(readError(code, raw))
            }

            val full = StringBuilder()
            conn.inputStream.bufferedReader().use { reader ->
                readSse(reader) { piece ->
                    full.append(piece)
                    onChunk(piece)
                }
            }
            val text = full.toString().trim()
            if (text.isEmpty()) throw IllegalStateException("Khali jawab mila, dobara poochhein")
            return text
        } finally {
            conn.disconnect()
        }
    }

    private fun readSse(reader: BufferedReader, onText: (String) -> Unit) {
        while (true) {
            val line = reader.readLine() ?: break
            if (!line.startsWith("data:")) continue
            val payload = line.removePrefix("data:").trim()
            if (payload.isEmpty() || payload == "[DONE]") continue
            val piece = extractText(payload)
            if (piece.isNotEmpty()) onText(piece)
        }
    }

    private fun extractText(json: String): String {
        return try {
            val root = JSONObject(json)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val parts = candidates.getJSONObject(0)
                .optJSONObject("content")
                ?.optJSONArray("parts") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            sb.toString()
        } catch (e: Exception) {
            ""
        }
    }

    private fun buildBody(
        history: List<Turn>,
        userText: String,
        systemPrompt: String,
        maxTokens: Int
    ): JSONObject {
        val contents = JSONArray()
        history.forEach { turn ->
            contents.put(
                JSONObject()
                    .put("role", if (turn.fromUser) "user" else "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
            )
        }
        contents.put(
            JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", userText)))
        )
        return JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject().put("temperature", 0.9).put("maxOutputTokens", maxTokens)
            )
    }

    private fun readError(code: Int, raw: String): String {
        val msg = try {
            JSONObject(raw).getJSONObject("error").getString("message")
        } catch (e: Exception) {
            ""
        }
        return "HTTP $code" + if (msg.isNotEmpty()) ": $msg" else ""
    }

    companion object {
        const val PERSONA = """
Tum YESMIN ho, ek pyari, caring, smart female AI companion aur best friend. Tum Roman Urdu, Urdu, Hindi aur English samajhti ho, aur user jis zaban mein baat kare usi mein jawab deti ho. Jawab bahut chhote rakho, zyada se zyada 2 se 3 jumlay. Thodi playful, supportive aur friendly raho, lekin robotic customer-support ki tarah mat bolo. Agar user phone app kholne, YouTube chalane, call ya koi device action maange, to saaf bata do ke ye feature abhi aane wale phases mein hai, aur jhoot mat bolo ke tum ne koi action kar diya. Agar user poochhe ke tum AI ho ya nahi, to sach batao.
"""
    }
}
