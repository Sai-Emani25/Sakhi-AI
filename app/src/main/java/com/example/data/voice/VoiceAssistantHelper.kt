package com.example.data.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceAssistantHelper"

class VoiceAssistantHelper(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var currentUtteranceId: String? = null
    private var pendingSpeech: Triple<String, String, String?>? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeSpeakingKey = MutableStateFlow<String?>(null)
    val activeSpeakingKey: StateFlow<String?> = _activeSpeakingKey.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                _isTtsReady.value = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId == currentUtteranceId) {
                            _isSpeaking.value = true
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == currentUtteranceId) {
                            _isSpeaking.value = false
                            _activeSpeakingKey.value = null
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (utteranceId == currentUtteranceId) {
                            _isSpeaking.value = false
                            _activeSpeakingKey.value = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId == currentUtteranceId) {
                            _isSpeaking.value = false
                            _activeSpeakingKey.value = null
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == currentUtteranceId) {
                            _isSpeaking.value = false
                            _activeSpeakingKey.value = null
                            _voiceError.value = "Could not play voice audio on this device."
                        }
                    }
                })
                pendingSpeech?.let { (text, lang, key) ->
                    pendingSpeech = null
                    speak(text, lang, key)
                }
            } else {
                ttsReady = false
                _isTtsReady.value = false
                _isSpeaking.value = false
                _activeSpeakingKey.value = null
                if (pendingSpeech != null) {
                    pendingSpeech = null
                    _voiceError.value = "Voice playback is unavailable on this device."
                }
                Log.w(TAG, "TextToSpeech initialization failed with status=$status")
            }
        }
    }

    fun speak(text: String, languageTag: String, speakingKey: String? = null) {
        val cleanedText = sanitizeForSpeech(text)
        if (cleanedText.isBlank()) return

        val engine = tts
        if (engine == null) {
            _voiceError.value = "Voice playback is unavailable on this device."
            return
        }
        if (!ttsReady) {
            pendingSpeech = Triple(cleanedText, languageTag, speakingKey)
            return
        }

        val desiredLocale = Locale.forLanguageTag(languageTag)
        val baseLocale = Locale.forLanguageTag(desiredLocale.language)
        val selectedLocale = when {
            engine.isLanguageAvailable(desiredLocale) >= TextToSpeech.LANG_AVAILABLE -> desiredLocale
            desiredLocale.language.isNotBlank() &&
                engine.isLanguageAvailable(baseLocale) >= TextToSpeech.LANG_AVAILABLE -> baseLocale
            engine.isLanguageAvailable(Locale.forLanguageTag("hi-IN")) >= TextToSpeech.LANG_AVAILABLE ->
                Locale.forLanguageTag("hi-IN")
            engine.isLanguageAvailable(Locale.forLanguageTag("en-IN")) >= TextToSpeech.LANG_AVAILABLE ->
                Locale.forLanguageTag("en-IN")
            else -> Locale.getDefault()
        }
        engine.language = selectedLocale
        engine.setSpeechRate(0.92f)

        val utteranceId = UUID.randomUUID().toString()
        currentUtteranceId = utteranceId
        _activeSpeakingKey.value = speakingKey
        _isSpeaking.value = true

        val result = engine.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            currentUtteranceId = null
            _isSpeaking.value = false
            _activeSpeakingKey.value = null
            _voiceError.value = "Unable to read this message aloud."
        }
    }

    fun stopSpeaking() {
        pendingSpeech = null
        currentUtteranceId = null
        tts?.stop()
        _isSpeaking.value = false
        _activeSpeakingKey.value = null
    }

    fun clearError() {
        _voiceError.value = null
    }

    fun startListening(
        languageTag: String,
        onTranscriptReady: (String) -> Unit
    ) {
        _voiceError.value = null
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _voiceError.value = "Voice input service is not available on this device."
            return
        }

        stopSpeaking()
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _isListening.value = false
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    _voiceError.value = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Did not catch that clearly. Please speak again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard. Tap the mic to try again."
                        SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed for voice chat."
                        else -> "Voice recognition unavailable right now (code $error)."
                    }
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    if (spoken.isNotEmpty()) {
                        onTranscriptReady(spoken)
                    } else {
                        _voiceError.value = "Could not understand speech. Please try again."
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        _isListening.value = true
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        _isListening.value = false
        speechRecognizer?.stopListening()
    }

    fun release() {
        stopSpeaking()
        tts?.shutdown()
        tts = null
        ttsReady = false
        _isTtsReady.value = false
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    companion object {
        internal fun sanitizeForSpeech(raw: String): String {
            return raw
                .replace(Regex("[*_`~#]+"), " ")
                .replace(Regex("^\\s*[-•]\\s+", RegexOption.MULTILINE), "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}
