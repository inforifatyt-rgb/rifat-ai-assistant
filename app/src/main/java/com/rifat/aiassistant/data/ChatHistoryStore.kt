package com.rifat.aiassistant.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// History stays on the phone only, in a private file. Last 100 messages kept.
class ChatHistoryStore(context: Context) {
    private val file = File(context.filesDir, "chat_history.json")

    fun load(): List<ChatMessage> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                ChatMessage(o.getString("role"), o.getString("text"), o.optLong("timeMillis"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(messages: List<ChatMessage>) {
        try {
            val arr = JSONArray()
            for (m in messages.takeLast(100)) {
                arr.put(
                    JSONObject()
                        .put("role", m.role)
                        .put("text", m.text)
                        .put("timeMillis", m.timeMillis)
                )
            }
            file.writeText(arr.toString())
        } catch (e: Exception) {
            // History failing must never crash the chat
        }
    }

    fun clear() {
        if (file.exists()) file.delete()
    }
}
