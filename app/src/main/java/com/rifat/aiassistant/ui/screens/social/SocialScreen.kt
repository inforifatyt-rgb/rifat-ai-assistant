package com.rifat.aiassistant.ui.screens.social

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rifat.aiassistant.social.ConnectionStatus
import com.rifat.aiassistant.social.PostStatus
import com.rifat.aiassistant.social.SocialPlatforms
import com.rifat.aiassistant.social.SocialPost
import com.rifat.aiassistant.social.SocialViewModel
import com.rifat.aiassistant.ui.theme.DangerRed
import com.rifat.aiassistant.ui.theme.GlassBorder
import com.rifat.aiassistant.ui.theme.GlassWhite
import com.rifat.aiassistant.ui.theme.IceWhite
import com.rifat.aiassistant.ui.theme.LavenderText
import com.rifat.aiassistant.ui.theme.MistGrey
import com.rifat.aiassistant.ui.theme.PrimaryViolet
import com.rifat.aiassistant.ui.theme.SuccessGreen
import com.rifat.aiassistant.ui.theme.WarningAmber

// Social Hub: platforms, create post, and the offline queue — all in one place.
// Nothing here claims a post succeeded when it did not. The status chip shows the truth.
@Composable
fun SocialScreen(
    onCreatePost: () -> Unit = {},
    onConnect: (String) -> Unit = {}
) {
    val app = LocalContext.current.applicationContext as Application
    val vm: SocialViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SocialViewModel(app) as T
        }
    })
    val posts by vm.posts.collectAsState()
    val connections by vm.connections.collectAsState()
    val message by vm.message.collectAsState()
    val isBusy by vm.isBusy.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Social Hub", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = IceWhite)
        Text(
            "Post and upload on your behalf. Offline posts wait in the queue.",
            fontSize = 14.sp,
            color = LavenderText,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        Button(
            onClick = onCreatePost,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("✍️ Create Post")
        }

        Text("Platforms", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = IceWhite, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
        for (name in SocialPlatforms.ALL) {
            val status = connections[name] ?: ConnectionStatus.NOT_CONNECTED
            Card(
                colors = CardDefaults.cardColors(containerColor = GlassWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IceWhite)
                        Text(
                            if (status == ConnectionStatus.CONNECTED) "Connected" else "Not connected",
                            fontSize = 13.sp,
                            color = if (status == ConnectionStatus.CONNECTED) SuccessGreen else WarningAmber
                        )
                    }
                    OutlinedButton(onClick = { onConnect(name) }) {
                        Text("Connect")
                    }
                }
            }
        }

        Text("Queue", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = IceWhite, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
        if (posts.isEmpty()) {
            Text("No posts yet. Create your first post above.", fontSize = 14.sp, color = MistGrey)
        }
        for (post in posts) {
            PostCard(
                post = post,
                onRetry = { vm.retryFailed() },
                onDelete = { vm.deletePost(post.id) }
            )
        }
        if (posts.isNotEmpty()) {
            Button(
                onClick = { vm.retryFailed() },
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            ) {
                Text(if (isBusy) "Retrying..." else "🔁 Retry queued / failed")
            }
        }

        if (message.isNotEmpty()) {
            Text(message, fontSize = 14.sp, color = LavenderText, modifier = Modifier.padding(top = 16.dp))
        }
    }
}

@Composable
private fun PostCard(post: SocialPost, onRetry: () -> Unit, onDelete: () -> Unit) {
    val statusColor = when (post.status) {
        PostStatus.POSTED -> SuccessGreen
        PostStatus.QUEUED -> WarningAmber
        PostStatus.FAILED -> DangerRed
        PostStatus.UPLOADING -> PrimaryViolet
        PostStatus.DRAFT -> MistGrey
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassWhite),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(post.status.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = statusColor)
                Text(post.platforms.joinToString(", "), fontSize = 12.sp, color = MistGrey)
            }
            if (post.text.isNotBlank()) {
                Text(post.text, fontSize = 15.sp, color = IceWhite, modifier = Modifier.padding(top = 8.dp))
            }
            if (!post.videoUri.isNullOrBlank()) {
                Text("🎬 Video: ${post.videoUri}", fontSize = 12.sp, color = MistGrey, modifier = Modifier.padding(top = 4.dp))
            }
            if (!post.error.isNullOrBlank()) {
                Text(post.error!!, fontSize = 12.sp, color = DangerRed, modifier = Modifier.padding(top = 6.dp))
            }
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (post.status == PostStatus.FAILED || post.status == PostStatus.QUEUED) {
                    OutlinedButton(onClick = onRetry) { Text("Retry") }
                }
                OutlinedButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
