package com.rifat.aiassistant.ui.voice

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

// Phase 3 prep: Bangla (bn-BD) first, English (en-US) fallback.
// RECORD_AUDIO permission must be granted by the user at runtime before listening.
// Wake-word is NOT in this file — continuous listening needs a foreground service, Phase 6.
class VoiceViewModel(app: Application) : AndroidViewModel(app) {
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    private val _heardText = MutableStateFlow("")
    val heardText: StateFlow<String> = _heardText

    private val _status = MutableStateFlow("মাইক চাপুন, তারপর বলুন।")
    val status: StateFlow<String> = _status

    init {
        tts = TextToSpeech(app) { statusCode ->
            if (statusCode == TextToSpeech.SUCCESS) {
                // Try Bangla first, fall back to English if Bangla voice is missing
                val bn = tts?.setLanguage(Locale.forLanguageTag("bn-BD"))
                if (bn == TextToSpeech.LANG_MISSING_DATA || bn == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.US)
                }
            }
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        _isSpeaking.value = true
        _status.value = "বলছি..."
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "rifat-tts")
        _isSpeaking.value = false
        _status.value = "বলা শেষ।"
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        _status.value = "বলা থামানো হয়েছে।"
    }

    fun startListening(languageTag: String = "bn-BD") {
        val ctx = getApplication<Application>()
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            _status.value = "এই ফোনে Speech Recognition পাওয়া যায়নি।"
            return
        }
        recognizer = SpeechRecognizer.createSpeechRecognizer(ctx)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _isListening.value = true
                _status.value = "শুনছি..."
            }
            override fun onResults(results: Bundle?) {
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                _heardText.value = list?.firstOrNull() ?: ""
                _isListening.value = false
                _status.value = "শোনা শেষ।"
            }
            override fun onError(error: Int) {
                _isListening.value = false
                _status.value = "শুনতে সমস্যা হয়েছে (কোড $error)। আবার চেষ্টা করুন।"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { _isListening.value = false }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer?.startListening(intent)
    }

    fun stopListening() {
        recognizer?.stopListening()
        _isListening.value = false
    }

    override fun onCleared() {
        recognizer?.destroy()
        tts?.shutdown()
        super.onCleared()
    }
}
