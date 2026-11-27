package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.example.domain.model.AssistantLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val SPEECH_TAG = "SpeechEngine"

class SpeechEngine(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeSession = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    fun isRecognitionAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context.applicationContext)

    fun startListening(
        language: AssistantLanguage,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        mainHandler.post {
            if (!isRecognitionAvailable()) {
                onError("Speech recognition service is not available on this device.")
                return@post
            }

            // Guarantee no duplicate microphone sessions
            stopInternal()

            try {
                val recognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                speechRecognizer = recognizer
                activeSession = true
                _isListening.value = true
                _partialTranscript.value = ""

                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {
                        _rmsLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _isListening.value = false
                    }

                    override fun onError(error: Int) {
                        val message = mapSpeechError(error)
                        Log.w(SPEECH_TAG, "Speech recognition error $error: $message")
                        stopInternal()
                        onError(message)
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull().orEmpty().trim()
                        stopInternal()
                        if (text.isNotBlank()) {
                            onResult(text)
                        } else {
                            onError("Could not hear anything clearly. Please try again.")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            .orEmpty()
                        if (partial.isNotBlank()) {
                            _partialTranscript.value = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechLocaleTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                recognizer.startListening(intent)
            } catch (e: Exception) {
                Log.e(SPEECH_TAG, "Failed to start speech recognizer", e)
                stopInternal()
                onError(e.localizedMessage ?: "Microphone failed to start.")
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            stopInternal()
        }
    }

    private fun stopInternal() {
        activeSession = false
        _isListening.value = false
        _rmsLevel.value = 0f
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(SPEECH_TAG, "Error releasing SpeechRecognizer: ${e.message}")
        }
        speechRecognizer = null
    }

    private fun mapSpeechError(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
        SpeechRecognizer.ERROR_CLIENT -> "Speech recognizer stopped."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
        SpeechRecognizer.ERROR_NETWORK -> "Speech service network error."
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech service timed out."
        SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Try speaking clearly."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Microphone was busy. Resetting..."
        SpeechRecognizer.ERROR_SERVER -> "Speech server unavailable."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out with no speech."
        else -> "Speech recognition error ($error)."
    }
}
