package com.rifat.aiassistant.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rifat.aiassistant.ui.theme.GlassBorder
import com.rifat.aiassistant.ui.theme.GlassWhite
import com.rifat.aiassistant.ui.theme.IceWhite
import com.rifat.aiassistant.ui.theme.LavenderText
import com.rifat.aiassistant.ui.theme.PrimaryViolet
import com.rifat.aiassistant.ui.theme.auroraGradient
import com.rifat.aiassistant.ui.theme.orbGradient

// Home: Dribbble Orb + Aurora combined style.
// The glowing orb is the assistant's face. It slowly pulses (breathing).
// UI text is in English (user preference). Chat still supports Bangla + English.
@Composable
fun HomeScreen(
    onChat: () -> Unit = {},
    onSettings: () -> Unit = {},
    onVoice: () -> Unit = {},
    onMemory: () -> Unit = {},
    onTools: () -> Unit = {},
    onAiTools: () -> Unit = {},
    onSocial: () -> Unit = {}
) {
    var input by remember { mutableStateOf("") }
    var greeting by remember { mutableStateOf("Hi, Rifat! I'm listening — what can I do?") }

    // Orb breathing animation: slow pulse, no new library needed.
    val pulse = rememberInfiniteTransition(label = "orbPulse")
    val orbScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(text = "RIFAT AI ASSISTANT", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = IceWhite)
        Text(
            text = greeting,
            fontSize = 16.sp,
            color = LavenderText,
            modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
        )

        // Glowing orb: tap it to talk (opens Voice screen).
        Box(
            modifier = Modifier
                .size(140.dp)
                .scale(orbScale)
                .background(brush = orbGradient(), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onVoice,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier.size(96.dp)
            ) {
                Text("🎙️", fontSize = 32.sp)
            }
        }

        // Glass card: quick input.
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassWhite),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Type here...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            greeting = "You wrote: $input"
                            input = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("Send")
                }
            }
        }

        // Social Hub: the new main feature (Social v1).
        Button(
            onClick = onSocial,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(brush = auroraGradient(), shape = RoundedCornerShape(20.dp))
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("📱 Social Hub — Post & Upload", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IceWhite)
            }
        }

        Button(onClick = onChat, modifier = Modifier.padding(top = 12.dp)) {
            Text("💬 Open AI Chat")
        }
        Button(onClick = onSettings, modifier = Modifier.padding(top = 8.dp)) {
            Text("⚙️ Settings / API Key")
        }
        Button(onClick = onVoice, modifier = Modifier.padding(top = 8.dp)) {
            Text("🎙️ Voice")
        }
        Button(onClick = onMemory, modifier = Modifier.padding(top = 8.dp)) {
            Text("🧠 Memory")
        }
        Button(onClick = onTools, modifier = Modifier.padding(top = 8.dp)) {
            Text("🛠️ Tools")
        }
        Button(onClick = onAiTools, modifier = Modifier.padding(top = 8.dp)) {
            Text("🔍 AI Tools")
        }
    }
}
