package com.rifat.aiassistant.ui.screens

import android.app.Application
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rifat.aiassistant.data.MemoryStore

// View, add and delete saved information. No sensitive data is saved without the user typing it.
@Composable
fun MemoryScreen() {
    val app = LocalContext.current.applicationContext as Application
    val store = remember { MemoryStore(app) }
    var items by remember { mutableStateOf(store.load()) }
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("🧠 মেমোরি — যা মনে রাখতে চান", modifier = Modifier.padding(bottom = 12.dp))
        OutlinedTextField(
            value = key, onValueChange = { key = it },
            label = { Text("বিষয় (যেমন: প্রিয় রং)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = value, onValueChange = { value = it },
            label = { Text("তথ্য (যেমন: নীল)") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Button(
            onClick = {
                if (key.isNotBlank() && value.isNotBlank()) {
                    items = store.add(key.trim(), value.trim())
                    key = ""; value = ""
                }
            },
            modifier = Modifier.padding(top = 12.dp)
        ) { Text("মনে রাখুন") }
        LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
            items(items) { m ->
                Text("${m.key}: ${m.value}", modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                Button(onClick = { items = store.delete(m.key) }) { Text("মুছুন") }
            }
            if (items.isEmpty()) {
                item { Text("এখনো কিছু মনে রাখা হয়নি।") }
            }
        }
        Button(
            onClick = { store.clearAll(); items = emptyList() },
            modifier = Modifier.padding(top = 16.dp)
        ) { Text("সব মেমোরি মুছুন") }
    }
}
