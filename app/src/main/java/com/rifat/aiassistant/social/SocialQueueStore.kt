package com.rifat.aiassistant.social

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// The post queue stays on the phone only, in a private JSON file.
// No internet is needed to save a post. It waits in the queue until internet returns.
class SocialQueueStore(context: Context) {
    private val file = File(context.filesDir, "social_queue.json")

    fun load(): List<SocialPost> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val platforms = mutableSetOf<String>()
                val pArr = o.optJSONArray("platforms")
                if (pArr != null) {
                    for (j in 0 until pArr.length()) platforms.add(pArr.getString(j))
                }
                SocialPost(
                    id = o.optString("id", ""),
                    text = o.optString("text", ""),
                    videoUri = if (o.isNull("videoUri")) null else o.optString("videoUri"),
                    platforms = platforms,
                    status = try {
                        PostStatus.valueOf(o.optString("status", "DRAFT"))
                    } catch (e: Exception) {
                        PostStatus.DRAFT
                    },
                    createdAt = o.optLong("createdAt", 0L),
                    error = if (o.isNull("error")) null else o.optString("error")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(posts: List<SocialPost>) {
        try {
            val arr = JSONArray()
            for (p in posts) {
                val o = JSONObject()
                    .put("id", p.id)
                    .put("text", p.text)
                    .put("videoUri", p.videoUri)
                    .put("status", p.status.name)
                    .put("createdAt", p.createdAt)
                    .put("error", p.error)
                val pArr = JSONArray()
                for (name in p.platforms) pArr.put(name)
                o.put("platforms", pArr)
                arr.put(o)
            }
            file.writeText(arr.toString())
        } catch (e: Exception) {
            // Queue failing must never crash the app
        }
    }

    fun add(post: SocialPost): List<SocialPost> {
        val updated = load() + post
        save(updated)
        return updated
    }

    fun update(post: SocialPost): List<SocialPost> {
        val updated = load().map { if (it.id == post.id) post else it }
        save(updated)
        return updated
    }

    fun delete(id: String): List<SocialPost> {
        val updated = load().filter { it.id != id }
        save(updated)
        return updated
    }
}

// Which platforms are connected? Saved on the phone only.
// For Social v1 nothing is connected yet. This store only saves CONNECTED = true
// after a real login is added later. It never fakes a login.
class SocialConnectionStore(context: Context) {
    private val file = File(context.filesDir, "social_connections.json")

    fun load(): Map<String, Boolean> {
        if (!file.exists()) return emptyMap()
        return try {
            val o = JSONObject(file.readText())
            val result = mutableMapOf<String, Boolean>()
            for (name in SocialPlatforms.ALL) {
                if (o.has(name)) result[name] = o.getBoolean(name)
            }
            result
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun isConnected(platform: String): Boolean {
        return load()[platform] == true
    }

    fun setConnected(platform: String, connected: Boolean): Map<String, Boolean> {
        val updated = load().toMutableMap()
        updated[platform] = connected
        try {
            val o = JSONObject()
            for ((key, value) in updated) o.put(key, value)
            file.writeText(o.toString())
        } catch (e: Exception) {
            // Saving failing must never crash the app
        }
        return updated
    }
}
