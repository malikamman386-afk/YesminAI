package com.yesmin.ai.data.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Turn(val fromUser: Boolean, val text: String)

class GeminiClient {

    suspend fun generate(
        apiKey: String,
        model: String,
        history: List<Turn>,
        userText: String,
        systemPrompt: String,
        maxTokens: Int = 600
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            val conn = url.openConnection() as HttpURLConnection
            try {
                conn.requestMethod = "POST"
                conn.connectTimeout = 15_000
                conn.readTimeout = 60_000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.setRequestProperty("x-goog-api-key", apiKey)

                val body = buildBody(history, userText, systemPrompt, maxTokens).toString()
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

                val code = conn.responseCode
                val ok = code in 200..299
                val raw = (if (ok) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() } ?: ""
                if (!ok) throw IllegalStateException(readError(code, raw))
                parseReply(raw)
            } finally {
                conn.disconnect()
            }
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

    private fun parseReply(raw: String): String {
        val root = JSONObject(raw)
        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            throw IllegalStateException("Jawab nahi mila (ho sakta hai safety filter ne rok diya ho)")
        }
        val parts = candidates.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
            ?: throw IllegalStateException("Khali jawab mila")
        val sb = StringBuilder()
        for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
        val text = sb.toString().trim()
        if (text.isEmpty()) throw IllegalStateException("Khali jawab mila")
        return text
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
Tum YESMIN ho, ek pyari, caring, smart female AI companion aur best friend. Tum Roman Urdu, Urdu, Hindi aur English samajhti ho, aur user jis zaban mein baat kare usi mein jawab deti ho. Jawab chhote rakho, zyada se zyada 3 se 4 jumlay, kyunki tumhara jawab bola jayega. Thodi playful, supportive aur friendly raho, lekin robotic customer-support ki tarah mat bolo. Agar user phone app kholne, YouTube chalane, call, message ya koi device action maange, to saaf bata do ke ye feature abhi aane wale phases mein hai, aur jhoot mat bolo ke tum ne koi action kar diya. Agar user poochhe ke tum AI ho ya nahi, to sach batao.
"""
    }
}
