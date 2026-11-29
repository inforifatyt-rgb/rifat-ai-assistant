package com.rifat.aiassistant.social

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Checks internet the honest way: is the phone online right now?
object SocialNetworkHelper {
    fun isOnline(context: Context): Boolean {
        return try {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = manager.activeNetwork ?: return false
            val caps = manager.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }
}

// The queue boss. It saves every post first, then tries to post it.
// Rules:
// - No internet = post stays QUEUED, it waits. It is never marked as posted.
// - A platform is tried only if it is connected. Not connected = skipped, with a reason.
// - A post is POSTED only when every selected platform really posted.
// - Any failure = FAILED, with the reason saved in the post, so the user can retry.
class SocialRepository(context: Context) {
    private val appContext = context.applicationContext
    private val queueStore = SocialQueueStore(appContext)
    private val connectionStore = SocialConnectionStore(appContext)

    fun loadPosts(): List<SocialPost> = queueStore.load()

    fun loadConnections(): Map<String, ConnectionStatus> {
        val saved = connectionStore.load()
        val result = mutableMapOf<String, ConnectionStatus>()
        for (name in SocialPlatforms.ALL) {
            result[name] = if (saved[name] == true) ConnectionStatus.CONNECTED else ConnectionStatus.NOT_CONNECTED
        }
        return result
    }

    fun isOnline(): Boolean = SocialNetworkHelper.isOnline(appContext)

    /** Save a new post as QUEUED, then try to post it if internet is available. */
    suspend fun createPost(text: String, videoUri: String?, platforms: Set<String>): SocialPost {
        val post = SocialPost(text = text.trim(), videoUri = videoUri, platforms = platforms, status = PostStatus.QUEUED)
        queueStore.add(post)
        return publish(post)
    }

    /** Save a draft without trying to post. */
    fun saveDraft(text: String, videoUri: String?, platforms: Set<String>): SocialPost {
        val post = SocialPost(text = text.trim(), videoUri = videoUri, platforms = platforms, status = PostStatus.DRAFT)
        queueStore.add(post)
        return post
    }

    /** Try to post one queued/draft post. Returns the updated post. */
    suspend fun publish(post: SocialPost): SocialPost {
        if (!isOnline()) {
            val waiting = post.copy(
                status = PostStatus.QUEUED,
                error = "No internet — the post is waiting in the queue. It will post when internet returns. / নেট নেই — পোস্ট কিউতে অপেক্ষা করছে।"
            )
            queueStore.update(waiting)
            return waiting
        }
        val uploading = post.copy(status = PostStatus.UPLOADING, error = null)
        queueStore.update(uploading)

        val done = withContext(Dispatchers.IO) { tryPublish(uploading) }
        queueStore.update(done)
        return done
    }

    /** Try every selected platform, only if connected. Never claims success when it failed. */
    private suspend fun tryPublish(post: SocialPost): SocialPost {
        val failures = mutableListOf<String>()
        val successes = mutableListOf<String>()
        for (platformName in post.platforms) {
            if (!connectionStore.isConnected(platformName)) {
                failures.add("$platformName: not connected yet — connect it first.")
                continue
            }
            val connector = connectorFor(platformName)
            if (connector == null) {
                failures.add("$platformName: no connector yet.")
                continue
            }
            if (!connector.canPost()) {
                failures.add("$platformName: login is not finished yet.")
                continue
            }
            val result = connector.post(post)
            if (result.isSuccess) {
                successes.add(platformName)
            } else {
                failures.add("$platformName: ${result.exceptionOrNull()?.message ?: "failed"}")
            }
        }
        return if (failures.isEmpty() && successes.isNotEmpty()) {
            post.copy(status = PostStatus.POSTED, error = null)
        } else if (failures.isEmpty()) {
            post.copy(status = PostStatus.FAILED, error = "No platform was selected.")
        } else {
            post.copy(status = PostStatus.FAILED, error = failures.joinToString("\n"))
        }
    }

    /** Retry all QUEUED and FAILED posts, but only when internet is back. */
    suspend fun retryQueued(): List<SocialPost> {
        if (!isOnline()) return queueStore.load()
        val posts = queueStore.load()
        for (post in posts) {
            if (post.status == PostStatus.QUEUED || post.status == PostStatus.FAILED) {
                publish(post)
            }
        }
        return queueStore.load()
    }

    fun deletePost(id: String): List<SocialPost> = queueStore.delete(id)
}
