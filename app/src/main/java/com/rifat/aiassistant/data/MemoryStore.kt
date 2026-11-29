package com.rifat.aiassistant.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Phase 4 prep: user-controlled memory. Facts and notes stay on the phone only.
// Nothing sensitive is saved unless the user types it here themselves.
data class MemoryItem(
    val key: String,
    val value: String
)

class MemoryStore(context: Context) {
    private val file = File(context.filesDir, "memory.json")

    fun load(): List<MemoryItem> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                MemoryItem(o.getString("key"), o.getString("value"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(items: List<MemoryItem>) {
        try {
            val arr = JSONArray()
            for (m in items) {
                arr.put(JSONObject().put("key", m.key).put("value", m.value))
            }
            file.writeText(arr.toString())
        } catch (e: Exception) {
            // Memory failing must never crash the app
        }
    }

    fun add(key: String, value: String): List<MemoryItem> {
        val items = load().toMutableList()
        items.removeAll { it.key == key }
        items.add(MemoryItem(key, value))
        save(items)
        return items
    }

    fun delete(key: String): List<MemoryItem> {
        val items = load().filter { it.key != key }
        save(items)
        return items
    }

    fun clearAll() {
        if (file.exists()) file.delete()
    }
}
