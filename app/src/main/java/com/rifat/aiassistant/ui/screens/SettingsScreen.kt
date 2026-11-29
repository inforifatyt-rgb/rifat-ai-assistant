package com.rifat.aiassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.rifat.aiassistant.data.SettingsStore
import kotlinx.coroutines.launch

// Key is stored only on this phone (DataStore). Never put it in code or share screenshots of it.
@Composable
fun SettingsScreen() {
    val app = LocalContext.current.applicationContext as Application
    val store = remember { SettingsStore(app) }
    val scope = rememberCoroutineScope()
    var apiKey by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("gemini-2.0-flash") }
    var saved by remember { mutableStateOf("") }

    // Load saved values when the screen opens, so the user can see the key is saved
    // (shown as dots, the real key is never displayed).
    LaunchedEffect(Unit) {
        val savedKey = store.getApiKey()
        if (savedKey.isNotBlank()) {
            apiKey = savedKey
            saved = "Key সেভ আছে। বদলাতে চাইলে নতুন Key বসিয়ে আবার সেভ করুন।"
        }
        model = store.getModel()
    }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("Settings — API Configuration", modifier = Modifier.padding(bottom = 16.dp))
        Text("Google AI Studio (aistudio.google.com) থেকে ফ্রি Gemini API Key নিন, এখানে বসান।")
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("Gemini API Key") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("Model (যেমন gemini-2.0-flash)") },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        )
        Button(
            onClick = {
                if (apiKey.isBlank()) {
                    saved = "আগে Gemini API Key-এর ঘরে Key বসান, তারপর সেভ করুন।"
                    return@Button
                }
                saved = "সেভ হচ্ছে..."
                scope.launch {
                    try {
                        store.saveApiKey(apiKey)
                        store.saveModel(model)
                        // Verify the key was really written before telling the user.
                        val check = store.getApiKey()
                        saved = if (check == apiKey.trim()) {
                            "সেভ হয়েছে। Key শুধু এই ফোনেই থাকবে।"
                        } else {
                            "সেভ হয়নি — আবার চেষ্টা করুন।"
                        }
                    } catch (e: Exception) {
                        saved = "সেভ হয়নি: ${e.message}"
                    }
                }
            },
            modifier = Modifier.padding(top = 16.dp)
        ) { Text("সেভ করুন") }
        if (saved.isNotEmpty()) Text(saved, modifier = Modifier.padding(top = 12.dp))
    }
}
