package com.rifat.aiassistant.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rifat.aiassistant.data.SearchResult
import com.rifat.aiassistant.data.WebSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Phase 6 prep: calculator (offline, free), web search (free, internet needed).
// Image/video generation is NOT here — paid API লাগে, আগে অনুমতি নিয়ে যোগ করা হবে।
@Composable
fun AiToolsScreen() {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<SearchResult>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var calcInput by remember { mutableStateOf("") }
    var calcResult by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("🔍 ওয়েব সার্চ", modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("কী খুঁজবেন?") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    status = "খুঁজছি..."
                    val found = withContext(Dispatchers.IO) { WebSearch.search(query) }
                    results = found
                    status = if (found.isEmpty()) "কিছু পাওয়া যায়নি বা ইন্টারনেট নেই।" else "${found.size}টি ফলাফল।"
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) { Text("সার্চ করুন") }
        Text(status, modifier = Modifier.padding(top = 8.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(results) { r ->
                Text("${r.title}\n${r.url}", modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
            }
        }
        Text("🧮 ক্যালকুলেটর", modifier = Modifier.padding(top = 8.dp))
        OutlinedTextField(
            value = calcInput, onValueChange = { calcInput = it },
            label = { Text("যেমন: 12 + 8") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                calcResult = try {
                    val parts = calcInput.trim().split(" ")
                    if (parts.size == 3) {
                        val a = parts[0].toDouble()
                        val b = parts[2].toDouble()
                        val out = when (parts[1]) {
                            "+" -> a + b
                            "-" -> a - b
                            "*", "x" -> a * b
                            "/" -> if (b != 0.0) a / b else Double.NaN
                            else -> Double.NaN
                        }
                        "ফল: $out"
                    } else "লিখুন এভাবে: 12 + 8"
                } catch (e: Exception) {
                    "হিসাব করা যায়নি।"
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) { Text("হিসাব করুন") }
        if (calcResult.isNotEmpty()) Text(calcResult, modifier = Modifier.padding(top = 8.dp))
    }
}
