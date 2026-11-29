package com.rifat.aiassistant.social

// One platform that can post. Every platform follows this same shape.
// IMPORTANT: Social v1 connectors are honest stubs. They do NOT post anything yet
// and they do NOT fake a success. Each one says clearly what login / approval
// is still needed. No API key, token or password is in this file.

// A platform returns Result.success(postIdOrUrl) only when it really posted.
// Otherwise it returns Result.failure with a clear reason.
interface SocialPlatform {
    val name: String
    fun canPost(): Boolean
    suspend fun post(post: SocialPost): Result<String>
}

private fun notConnected(platform: String, whatIsNeeded: String): Result<String> {
    return Result.failure(
        Exception(
            "$platform is not connected yet. $whatIsNeeded " +
                "Please connect $platform first from the Social Hub. / " +
                "$platform এখনো কানেক্ট হয়নি।"
        )
    )
}

class FacebookConnector : SocialPlatform {
    override val name: String = SocialPlatforms.FACEBOOK
    override fun canPost(): Boolean = false
    override suspend fun post(post: SocialPost): Result<String> {
        return notConnected(
            name,
            "Facebook needs Meta login + a Facebook Page, and the app needs " +
                "permission to publish to that Page (Meta Graph API)."
        )
    }
}

class YouTubeConnector : SocialPlatform {
    override val name: String = SocialPlatforms.YOUTUBE
    override fun canPost(): Boolean = false
    override suspend fun post(post: SocialPost): Result<String> {
        return notConnected(
            name,
            "YouTube needs Google sign-in (OAuth) + the YouTube Data API, " +
                "and a YouTube channel to upload the video to."
        )
    }
}

class InstagramConnector : SocialPlatform {
    override val name: String = SocialPlatforms.INSTAGRAM
    override fun canPost(): Boolean = false
    override suspend fun post(post: SocialPost): Result<String> {
        return notConnected(
            name,
            "Instagram needs a Business/Creator account linked to a Facebook Page, " +
                "plus Meta login (Instagram Graph API)."
        )
    }
}

class TikTokConnector : SocialPlatform {
    override val name: String = SocialPlatforms.TIKTOK
    override fun canPost(): Boolean = false
    override suspend fun post(post: SocialPost): Result<String> {
        return notConnected(
            name,
            "TikTok needs a TikTok Developer account + approval for the " +
                "Content Posting API, and TikTok login."
        )
    }
}

class LinkedInConnector : SocialPlatform {
    override val name: String = SocialPlatforms.LINKEDIN
    override fun canPost(): Boolean = false
    override suspend fun post(post: SocialPost): Result<String> {
        return notConnected(
            name,
            "LinkedIn needs LinkedIn sign-in (OAuth) + permission to post " +
                "on your profile or Page."
        )
    }
}

/** Pick the right connector for a platform name. Unknown name = no connector. */
fun connectorFor(platformName: String): SocialPlatform? {
    return when (platformName) {
        SocialPlatforms.FACEBOOK -> FacebookConnector()
        SocialPlatforms.YOUTUBE -> YouTubeConnector()
        SocialPlatforms.INSTAGRAM -> InstagramConnector()
        SocialPlatforms.TIKTOK -> TikTokConnector()
        SocialPlatforms.LINKEDIN -> LinkedInConnector()
        else -> null
    }
}
