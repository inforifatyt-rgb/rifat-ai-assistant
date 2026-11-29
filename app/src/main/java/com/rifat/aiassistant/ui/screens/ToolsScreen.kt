package com.rifat.aiassistant.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rifat.aiassistant.data.AutomationHelper

// Phase 5 prep: quick actions. Each button reports what the OS actually did.
@Composable
fun ToolsScreen() {
    val app = LocalContext.current.applicationContext as Application
    val helper = remember { AutomationHelper(app) }
    var result by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("🛠️ AI টুলস", modifier = Modifier.padding(bottom = 16.dp))
        Button(onClick = {
            result = if (helper.openSettingsPage()) "সেটিংস খোলা হয়েছে।" else "সেটিংস খোলা যায়নি।"
        }) { Text("সেটিংস খুলুন") }
        Button(
            onClick = {
                result = if (helper.shareText("Rifat AI Assistant থেকে শেয়ার করা")) "শেয়ার অপশন খোলা হয়েছে।" else "শেয়ার করা যায়নি।"
            },
            modifier = Modifier.padding(top = 12.dp)
        ) { Text("শেয়ার করুন") }
        Button(
            onClick = {
                result = if (helper.openWebsite("google.com")) "ব্রাউজার খোলা হয়েছে।" else "ব্রাউজার খোলা যায়নি।"
            },
            modifier = Modifier.padding(top = 12.dp)
        ) { Text("ওয়েবসাইট খুলুন") }
        if (result.isNotEmpty()) Text(result, modifier = Modifier.padding(top = 16.dp))
    }
}
