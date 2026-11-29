package com.rifat.aiassistant.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

// Gemini API via HTTPS, no extra library. Uses only HttpURLConnection + org.json (built into Android).
// Free-tier model default: gemini-2.0-flash. Check your own AI Studio quota before heavy use.
class GeminiRepository {

    suspend fun ask(
        apiKey: String,
        model: String,
        history: List<ChatMessage>,
        userText: String
    ): Result<String> {
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("API Key দেওয়া হয়নি। Settings-এ গিয়ে Gemini API Key বসান।")
            )
        }
        return try {
            val contents = JSONArray()
            // Last 10 messages only, to save tokens and cost
            for (m in (history + ChatMessage("user", userText)).takeLast(10)) {
                val parts = JSONArray().put(JSONObject().put("text", m.text))
                contents.put(
                    JSONObject()
                        .put("role", if (m.role == "assistant") "model" else "user")
                        .put("parts", parts)
                )
            }
            val body = JSONObject()
                .put("contents", contents)
                .put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "You are Rifat AI, a helpful personal assistant. Reply in the user's language (Bangla or English). Be concise and friendly."
                            )
                        )
                    )
                )
                .toString()

            val url = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 30000
                readTimeout = 30000
                doOutput = true
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            conn.disconnect()

            if (code !in 200..299) {
                return Result.failure(Exception("AI সার্ভার এরর ($code): $text"))
            }
            val answer = JSONObject(text)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
            Result.success(answer.trim())
        } catch (e: Exception) {
            Result.failure(Exception("ইন্টারনেট বা AI সমস্যা: ${e.message}"))
        }
    }
}
