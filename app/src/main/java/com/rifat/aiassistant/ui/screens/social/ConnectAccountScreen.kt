package com.rifat.aiassistant.ui.screens.social

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import com.rifat.aiassistant.social.SocialPlatforms
import com.rifat.aiassistant.social.SocialViewModel
import com.rifat.aiassistant.ui.theme.IceWhite
import com.rifat.aiassistant.ui.theme.LavenderText

// Simple steps for connecting one platform, in plain English.
// The "Connect" button below does NOT log in yet — real login (OAuth) is the
// next step, one platform at a time. It only shows the steps and keeps the
// status as "Not connected", so nothing is faked.
@Composable
fun ConnectAccountScreen(platform: String = SocialPlatforms.FACEBOOK, onBack: () -> Unit = {}) {
    val app = LocalContext.current.applicationContext as Application
    val vm: SocialViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SocialViewModel(app) as T
        }
    })
    val message by vm.message.collectAsState()
    val steps = connectSteps(platform)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Connect $platform", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = IceWhite)
        Text(
            "Status: Not connected yet. Follow the steps below — real login comes next, one platform at a time.",
            fontSize = 14.sp,
            color = LavenderText,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )
        for ((index, step) in steps.withIndex()) {
            Text("${index + 1}. $step", fontSize = 15.sp, color = IceWhite, modifier = Modifier.padding(vertical = 6.dp))
        }

        Button(
            onClick = { vm.connectionAttempt(platform) },
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
        ) {
            Text("Connect $platform")
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("← Back to Social Hub")
        }

        if (message.isNotEmpty()) {
            Text(message, fontSize = 14.sp, color = LavenderText, modifier = Modifier.padding(top = 16.dp))
        }
    }
}

/** Plain-English steps for each platform. Facebook first, as the user asked. */
fun connectSteps(platform: String): List<String> {
    return when (platform) {
        SocialPlatforms.FACEBOOK -> listOf(
            "Log in to Facebook with your own account.",
            "Choose the Facebook Page you want to post to.",
            "Give Rifat AI Assistant permission to publish to that Page (Meta login).",
            "After that, posts from the Social Hub can go to your Page."
        )
        SocialPlatforms.YOUTUBE -> listOf(
            "Sign in with the Google account that owns your YouTube channel.",
            "Allow the YouTube Data API to upload videos to your channel.",
            "Pick the channel, then upload from the Social Hub."
        )
        SocialPlatforms.INSTAGRAM -> listOf(
            "Use an Instagram Business or Creator account.",
            "Link that Instagram account to your Facebook Page.",
            "Log in with Meta, then posts can go through the Instagram Graph API."
        )
        SocialPlatforms.TIKTOK -> listOf(
            "Create a TikTok Developer account and ask for Content Posting access.",
            "Log in with TikTok and allow posting.",
            "After approval, videos can be uploaded from the Social Hub."
        )
        SocialPlatforms.LINKEDIN -> listOf(
            "Sign in with your LinkedIn account.",
            "Allow posting on your profile or Page.",
            "After that, posts from the Social Hub can go to LinkedIn."
        )
        else -> listOf("Log in with your $platform account first.")
    }
}
