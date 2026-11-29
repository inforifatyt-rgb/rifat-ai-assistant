package com.rifat.aiassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rifat.aiassistant.ui.voice.VoiceViewModel

@Composable
fun VoiceScreen() {
    val app = LocalContext.current.applicationContext as Application
    val vm: VoiceViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            return VoiceViewModel(app) as T
        }
    })
    val listening by vm.isListening.collectAsState()
    val speaking by vm.isSpeaking.collectAsState()
    val heard by vm.heardText.collectAsState()
    val status by vm.status.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎙️ ভয়েস অ্যাসিস্ট্যান্ট")
        Text(status, modifier = Modifier.padding(top = 12.dp, bottom = 24.dp))
        if (listening) Text("● শুনছি...")
        if (speaking) Text("● বলছি...")
        if (heard.isNotEmpty()) Text("শুনেছি: $heard", modifier = Modifier.padding(top = 12.dp))
        Button(
            onClick = { if (listening) vm.stopListening() else vm.startListening("bn-BD") },
            shape = CircleShape,
            modifier = Modifier.size(96.dp).padding(top = 16.dp)
        ) { Text(if (listening) "থামান" else "🎙️") }
        Button(
            onClick = { vm.stopSpeaking() },
            modifier = Modifier.padding(top = 16.dp)
        ) { Text("বলা থামান") }
    }
}
