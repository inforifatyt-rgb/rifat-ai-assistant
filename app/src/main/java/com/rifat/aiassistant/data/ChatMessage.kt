package com.rifat.aiassistant.data

// One chat bubble. role = "user" or "assistant"
data class ChatMessage(
    val role: String,
    val text: String,
    val timeMillis: Long = System.currentTimeMillis()
)
