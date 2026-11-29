package com.rifat.aiassistant.social

import java.util.UUID

// Status of a social post in the queue.
// DRAFT = saved but not sent yet. QUEUED = waiting for internet.
// UPLOADING = sending now. POSTED = posted OK. FAILED = could not post, see error.
enum class PostStatus {
    DRAFT, QUEUED, UPLOADING, POSTED, FAILED
}

// Is a platform connected yet? For now all start NOT_CONNECTED.
// Real login (OAuth) will set CONNECTED later, one platform at a time.
enum class ConnectionStatus {
    NOT_CONNECTED, CONNECTED
}

/** All platforms, in the order we build them: Facebook first, then YouTube, then the rest. */
object SocialPlatforms {
    const val FACEBOOK = "Facebook"
    const val YOUTUBE = "YouTube"
    const val INSTAGRAM = "Instagram"
    const val TIKTOK = "TikTok"
    const val LINKEDIN = "LinkedIn"

    val ALL: List<String> = listOf(FACEBOOK, YOUTUBE, INSTAGRAM, TIKTOK, LINKEDIN)
}

/**
 * One post to share on social media.
 * text = caption / post text. videoUri = picked video file (Uri as text), may be null.
 * platforms = which platforms to post to. error = why it failed, if it failed.
 */
data class SocialPost(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val videoUri: String? = null,
    val platforms: Set<String> = emptySet(),
    val status: PostStatus = PostStatus.DRAFT,
    val createdAt: Long = System.currentTimeMillis(),
    val error: String? = null
)
