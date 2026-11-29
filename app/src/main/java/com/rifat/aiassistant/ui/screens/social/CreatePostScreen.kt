package com.rifat.aiassistant.ui.screens.social

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rifat.aiassistant.social.SocialPlatforms
import com.rifat.aiassistant.social.SocialViewModel
import com.rifat.aiassistant.ui.theme.GlassBorder
import com.rifat.aiassistant.ui.theme.GlassWhite
import com.rifat.aiassistant.ui.theme.IceWhite
import com.rifat.aiassistant.ui.theme.LavenderText
import com.rifat.aiassistant.ui.theme.MistGrey
import com.rifat.aiassistant.ui.theme.PrimaryViolet

// Create a post: write a caption, pick platforms, optionally pick a video.
// Preview is shown before posting, so the user can check it first.
// "Post Now" tries to post right away. "Save to Queue" only saves it for later.
@Composable
fun CreatePostScreen(onDone: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as Application
    val vm: SocialViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SocialViewModel(app) as T
        }
    })
    val message by vm.message.collectAsState()
    val isBusy by vm.isBusy.collectAsState()

    var caption by remember { mutableStateOf("") }
    var videoUri by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf(setOf(SocialPlatforms.FACEBOOK)) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        videoUri = uri?.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Create Post", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = IceWhite)
        Text(
            "Write once, post to the platforms you choose.",
            fontSize = 14.sp,
            color = LavenderText,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            label = { Text("Caption / post text...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Text("Platforms", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IceWhite, modifier = Modifier.padding(top = 16.dp))
        for (name in SocialPlatforms.ALL) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = selected.contains(name),
                    onCheckedChange = { checked ->
                        selected = if (checked) selected + name else selected - name
                    }
                )
                Text(name, fontSize = 15.sp, color = IceWhite)
            }
        }

        OutlinedButton(
            onClick = { videoPicker.launch("video/*") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text(if (videoUri == null) "🎬 Pick a video (optional)" else "🎬 Video picked — tap to change")
        }
        if (videoUri != null) {
            Text("Video: $videoUri", fontSize = 12.sp, color = MistGrey, modifier = Modifier.padding(top = 6.dp))
        }

        // Preview before posting.
        Text("Preview", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IceWhite, modifier = Modifier.padding(top = 20.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassWhite),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(if (caption.isBlank()) "(No caption yet)" else caption, fontSize = 15.sp, color = IceWhite)
                Text(
                    "To: " + if (selected.isEmpty()) "(no platform chosen)" else selected.joinToString(", "),
                    fontSize = 13.sp,
                    color = MistGrey,
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (videoUri != null) {
                    Text("🎬 Video attached", fontSize = 13.sp, color = MistGrey, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        Button(
            onClick = { vm.createPost(caption, videoUri, selected) },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text(if (isBusy) "Posting..." else "📤 Post Now")
        }
        OutlinedButton(
            onClick = { vm.saveToQueue(caption, videoUri, selected) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("💾 Save to Queue")
        }
        OutlinedButton(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("← Back to Social Hub")
        }

        if (message.isNotEmpty()) {
            Text(message, fontSize = 14.sp, color = LavenderText, modifier = Modifier.padding(top = 16.dp))
        }
    }
}
