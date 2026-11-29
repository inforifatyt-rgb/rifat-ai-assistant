package com.rifat.aiassistant.social

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// MVVM ViewModel for the Social Hub. The screens only talk to this class,
// never directly to the queue file or the connectors.
class SocialViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SocialRepository(app)

    private val _posts = MutableStateFlow(repo.loadPosts())
    val posts: StateFlow<List<SocialPost>> = _posts

    private val _connections = MutableStateFlow(repo.loadConnections())
    val connections: StateFlow<Map<String, ConnectionStatus>> = _connections

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy

    fun refresh() {
        _posts.value = repo.loadPosts()
        _connections.value = repo.loadConnections()
    }

    /** Post now: save to the queue, then try to post. Shows the real result. */
    fun createPost(text: String, videoUri: String?, platforms: Set<String>) {
        if (text.isBlank() && videoUri.isNullOrBlank()) {
            _message.value = "Please write a caption or pick a video first."
            return
        }
        if (platforms.isEmpty()) {
            _message.value = "Please choose at least one platform."
            return
        }
        _isBusy.value = true
        viewModelScope.launch {
            val post = repo.createPost(text, videoUri, platforms)
            _posts.value = repo.loadPosts()
            _message.value = when (post.status) {
                PostStatus.POSTED -> "Posted! / পোস্ট হয়েছে।"
                PostStatus.QUEUED -> "No internet — saved in the queue. It will post when internet returns."
                else -> "Could not post yet: ${post.error ?: "please check the connection steps."}"
            }
            _isBusy.value = false
        }
    }

    /** Save to the queue without posting now. */
    fun saveToQueue(text: String, videoUri: String?, platforms: Set<String>) {
        if (text.isBlank() && videoUri.isNullOrBlank()) {
            _message.value = "Please write a caption or pick a video first."
            return
        }
        if (platforms.isEmpty()) {
            _message.value = "Please choose at least one platform."
            return
        }
        repo.saveDraft(text, videoUri, platforms)
        _posts.value = repo.loadPosts()
        _message.value = "Saved to the queue. / কিউতে সেভ হয়েছে।"
    }

    /** Try again for every queued / failed post (only works when internet is back). */
    fun retryFailed() {
        _isBusy.value = true
        viewModelScope.launch {
            _posts.value = repo.retryQueued()
            _message.value = if (repo.isOnline()) {
                "Retried the queue. Check each post's status."
            } else {
                "No internet yet — the queue is still waiting."
            }
            _isBusy.value = false
        }
    }

    fun deletePost(id: String) {
        _posts.value = repo.deletePost(id)
        _message.value = "Post deleted from the queue."
    }

    fun clearMessage() {
        _message.value = ""
    }

    // NOTE: there is no "mark as connected" button here on purpose.
    // A platform becomes CONNECTED only after a real login is added later.
    // The Connect screen only shows the steps and keeps the status NOT_CONNECTED.
    fun connectionAttempt(platform: String) {
        _message.value = "$platform login is not set up yet. Follow the steps on the Connect screen."
    }
}
