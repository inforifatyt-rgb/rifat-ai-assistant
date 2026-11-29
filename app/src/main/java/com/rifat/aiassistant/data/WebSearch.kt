package com.rifat.aiassistant.data

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SearchResult(val title: String, val url: String)

// Phase 6 prep: simple web search via DuckDuckGo HTML. Needs internet. No API key needed.
// Paid image/video AI is NOT included here — those need paid APIs, Phase 6 will ask before adding.
object WebSearch {
    fun search(query: String): List<SearchResult> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://html.duckduckgo.com/html/?q=$encoded")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "Mozilla/5.0")
                connectTimeout = 15000
                readTimeout = 15000
            }
            val html = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val regex = Regex("""class="result__a"[^>]*href="([^"]+)"[^>]*>(.*?)</a>""")
            regex.findAll(html).mapNotNull { m ->
                val title = m.groupValues[2].replace(Regex("<[^>]+>"), "").trim()
                val link = java.net.URLDecoder.decode(m.groupValues[1], "UTF-8")
                if (title.isNotEmpty()) SearchResult(title, link) else null
            }.take(5).toList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
