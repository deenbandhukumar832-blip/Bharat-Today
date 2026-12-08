package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class VoiceState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeArticleId: String? = null,
    val activeLanguage: AppLanguage? = null,
    val statusMessage: String? = null,
)

class VoiceReaderManager(context: Context) {
    private val _state = MutableStateFlow(VoiceState())
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            val ok = status == TextToSpeech.SUCCESS
            _state.value = _state.value.copy(isReady = ok)
            if (ok) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _state.value = _state.value.copy(isSpeaking = true, statusMessage = null)
                    }

                    override fun onDone(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            activeArticleId = null,
                            activeLanguage = null,
                        )
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            activeArticleId = null,
                            activeLanguage = null,
                            statusMessage = "Voice playback error"
                        )
                    }
                })
            }
        }
    }

    fun speak(articleId: String, text: String, language: AppLanguage) {
        val engine = tts ?: return
        if (!_state.value.isReady) {
            _state.value = _state.value.copy(statusMessage = "Text-to-Speech engine initializing…")
            return
        }
        val locale = if (language == AppLanguage.HINDI) Locale("hi", "IN") else Locale("en", "IN")
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (language == AppLanguage.ENGLISH) {
                engine.setLanguage(Locale.US)
            } else {
                _state.value = _state.value.copy(
                    statusMessage = "Hindi TTS voice pack may need to be downloaded in device settings."
                )
            }
        }
        engine.setSpeechRate(0.95f)
        val utteranceId = UUID.randomUUID().toString()
        _state.value = _state.value.copy(
            isSpeaking = true,
            activeArticleId = articleId,
            activeLanguage = language,
            statusMessage = null,
        )
        engine.speak(text.take(3200), TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(
            isSpeaking = false,
            activeArticleId = null,
            activeLanguage = null,
        )
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
