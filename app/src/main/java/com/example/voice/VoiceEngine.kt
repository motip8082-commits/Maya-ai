package com.example.voice

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.domain.model.AssistantLanguage
import com.example.domain.model.MayaCharacter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

private const val VOICE_TAG = "VoiceEngine"

class VoiceEngine(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private val scope = CoroutineScope(Dispatchers.Main.immediate)
    private var lipSyncJob: Job? = null
    private var onSpeechFinishedCallback: (() -> Unit)? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _lipSyncIntensity = MutableStateFlow(0f)
    val lipSyncIntensity: StateFlow<Float> = _lipSyncIntensity.asStateFlow()

    private val _engineStatus = MutableStateFlow("Initializing offline TTS...")
    val engineStatus: StateFlow<String> = _engineStatus.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                _engineStatus.value = "Offline Android TTS Ready"
                setupProgressListener()
            } else {
                isReady = false
                _engineStatus.value = "TTS unavailable on this device ($status)"
                Log.e(VOICE_TAG, "TextToSpeech init failed with status $status")
            }
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
                startLipSyncCadence()
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                _lipSyncIntensity.value = 0.55f + Random.nextFloat() * 0.45f
            }

            override fun onDone(utteranceId: String?) {
                finishSpeaking(invokeCallback = true)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                finishSpeaking(invokeCallback = false)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(VOICE_TAG, "TTS error code: $errorCode")
                finishSpeaking(invokeCallback = false)
            }
        })
    }

    private fun startLipSyncCadence() {
        lipSyncJob?.cancel()
        lipSyncJob = scope.launch {
            while (isActive && _isSpeaking.value) {
                _lipSyncIntensity.value = 0.25f + Random.nextFloat() * 0.7f
                delay(110L)
            }
            _lipSyncIntensity.value = 0f
        }
    }

    private fun finishSpeaking(invokeCallback: Boolean) {
        scope.launch {
            _isSpeaking.value = false
            lipSyncJob?.cancel()
            _lipSyncIntensity.value = 0f
            val callback = onSpeechFinishedCallback
            onSpeechFinishedCallback = null
            if (invokeCallback) {
                callback?.invoke()
            }
        }
    }

    fun speak(
        text: String,
        character: MayaCharacter,
        language: AssistantLanguage,
        userSpeed: Float,
        onComplete: (() -> Unit)? = null
    ) {
        val cleanText = text
            .replace(Regex("[*_`#>]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleanText.isBlank()) {
            onComplete?.invoke()
            return
        }
        val engine = tts
        if (!isReady || engine == null) {
            Log.w(VOICE_TAG, "TTS not ready yet; skipping speech playback.")
            onComplete?.invoke()
            return
        }

        val containsDevanagari = cleanText.any { it in '\u0900'..'\u097F' }
        val targetLocale = when {
            containsDevanagari || language == AssistantLanguage.HINDI -> Locale.forLanguageTag("hi-IN")
            else -> Locale.forLanguageTag("en-IN")
        }
        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
        }

        engine.setPitch(character.defaultPitch)
        val combinedRate = (userSpeed * character.defaultRateMultiplier).coerceIn(0.55f, 1.85f)
        engine.setSpeechRate(combinedRate)

        onSpeechFinishedCallback = onComplete
        _isSpeaking.value = true
        startLipSyncCadence()

        val utteranceId = UUID.randomUUID().toString()
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stop() {
        onSpeechFinishedCallback = null
        _isSpeaking.value = false
        lipSyncJob?.cancel()
        _lipSyncIntensity.value = 0f
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(VOICE_TAG, "Error stopping TTS: ${e.message}")
        }
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isReady = false
    }
}
