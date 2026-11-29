package com.rifat.aiassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rifat.aiassistant.ui.chat.ChatViewModel

@Composable
fun ChatScreen() {
    val app = LocalContext.current.applicationContext as Application
    val vm: ChatViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            return ChatViewModel(app) as T
        }
    })
    val messages by vm.messages.collectAsState()
    val loading by vm.isLoading.collectAsState()
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(messages) { m ->
                Text(
                    text = (if (m.role == "user") "আপনি: " else "Rifat AI: ") + m.text,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                )
            }
            if (loading) {
                item { Text("লিখছে...", modifier = Modifier.padding(vertical = 6.dp)) }
            }
            if (messages.isEmpty()) {
                item { Text("হ্যালো! বাংলা বা English-এ লিখুন। API Key না থাকলে Settings-এ বসাতে হবে।") }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("লিখুন...") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { vm.send(input); input = "" },
                modifier = Modifier.padding(start = 8.dp)
            ) { Text("পাঠান") }
        }
    }
}
