package com.rifat.aiassistant.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rifat.aiassistant.data.ChatHistoryStore
import com.rifat.aiassistant.data.ChatMessage
import com.rifat.aiassistant.data.GeminiRepository
import com.rifat.aiassistant.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val settings = SettingsStore(app)
    private val historyStore = ChatHistoryStore(app)
    private val repo = GeminiRepository()

    private val _messages = MutableStateFlow(historyStore.load())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || _isLoading.value) return
        val updated = _messages.value + ChatMessage("user", clean)
        _messages.value = updated
        historyStore.save(updated)
        _isLoading.value = true

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val key = settings.getApiKey()
                val model = settings.getModel()
                repo.ask(key, model, _messages.value.dropLast(1), clean)
            }
            val reply = result.getOrElse { e ->
                "দুঃখিত, উত্তর দিতে পারিনি: ${e.message}"
            }
            val finalList = _messages.value + ChatMessage("assistant", reply)
            _messages.value = finalList
            historyStore.save(finalList)
            _isLoading.value = false
        }
    }

    fun clearHistory() {
        historyStore.clear()
        _messages.value = emptyList()
    }
}
