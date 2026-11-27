package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalAppPreferences
import com.example.data.local.MayaPreferencesStore
import com.example.data.remote.MayaAiRepository
import com.example.data.remote.MayaFirestoreRepository
import com.example.data.remote.PlannedActionResult
import com.example.device.DeviceControlExecutor
import com.example.domain.model.AssistantLanguage
import com.example.domain.model.AssistantTaskDoc
import com.example.domain.model.CharacterExpression
import com.example.domain.model.ChatMessageDoc
import com.example.domain.model.DeviceEnergyStatus
import com.example.domain.model.MayaCharacter
import com.example.domain.model.MemoryDoc
import com.example.domain.model.PendingSensitiveAction
import com.example.domain.model.UiState
import com.example.domain.model.UserProfileDoc
import com.example.domain.model.WeatherSnapshot
import com.example.voice.SpeechEngine
import com.example.voice.VoiceEngine
import com.example.voice.WakeWordBus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "MayaViewModel"

class MayaViewModel(
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String?,
    private val firestoreRepo: MayaFirestoreRepository,
    private val aiRepo: MayaAiRepository,
    private val prefsStore: MayaPreferencesStore,
    private val voiceEngine: VoiceEngine,
    private val speechEngine: SpeechEngine,
    private val deviceExecutor: DeviceControlExecutor
) : ViewModel() {

    val isSpeaking: StateFlow<Boolean> = voiceEngine.isSpeaking
    val lipSyncIntensity: StateFlow<Float> = voiceEngine.lipSyncIntensity
    val ttsStatus: StateFlow<String> = voiceEngine.engineStatus
    val isListening: StateFlow<Boolean> = speechEngine.isListening
    val partialTranscript: StateFlow<String> = speechEngine.partialTranscript
    val micRmsLevel: StateFlow<Float> = speechEngine.rmsLevel
    val wakeWordRunning: StateFlow<Boolean> = WakeWordBus.isRunning

    val preferences: StateFlow<LocalAppPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalAppPreferences())

    val profileState: StateFlow<UiState<UserProfileDoc?>> = firestoreRepo.observeProfile(currentUserId)
        .map<UserProfileDoc?, UiState<UserProfileDoc?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(VM_TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val memoriesState: StateFlow<UiState<List<MemoryDoc>>> = firestoreRepo.observeMemories(currentUserId)
        .map<List<MemoryDoc>, UiState<List<MemoryDoc>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(VM_TAG, "Error observing memories", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load memories"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val messagesState: StateFlow<UiState<List<ChatMessageDoc>>> = firestoreRepo.observeMessages(currentUserId)
        .map<List<ChatMessageDoc>, UiState<List<ChatMessageDoc>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(VM_TAG, "Error observing messages", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load chat history"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val tasksState: StateFlow<UiState<List<AssistantTaskDoc>>> = firestoreRepo.observeTasks(currentUserId)
        .map<List<AssistantTaskDoc>, UiState<List<AssistantTaskDoc>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(VM_TAG, "Error observing tasks", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load tasks"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _weatherState = MutableStateFlow(WeatherSnapshot())
    val weatherState: StateFlow<WeatherSnapshot> = _weatherState.asStateFlow()

    private val _energyStatus = MutableStateFlow(deviceExecutor.readDeviceEnergyStatus(aiReady = true))
    val energyStatus: StateFlow<DeviceEnergyStatus> = _energyStatus.asStateFlow()

    private val _pendingSensitiveAction = MutableStateFlow<PendingSensitiveAction?>(null)
    val pendingSensitiveAction: StateFlow<PendingSensitiveAction?> = _pendingSensitiveAction.asStateFlow()

    private val _activePlannedTask = MutableStateFlow<PlannedActionResult?>(null)
    val activePlannedTask: StateFlow<PlannedActionResult?> = _activePlannedTask.asStateFlow()

    private val _visionResult = MutableStateFlow<String?>(null)
    val visionResult: StateFlow<String?> = _visionResult.asStateFlow()

    private val _visionLoading = MutableStateFlow(false)
    val visionLoading: StateFlow<Boolean> = _visionLoading.asStateFlow()

    private val _visionError = MutableStateFlow<String?>(null)
    val visionError: StateFlow<String?> = _visionError.asStateFlow()

    private val _backupExportJson = MutableStateFlow<String?>(null)
    val backupExportJson: StateFlow<String?> = _backupExportJson.asStateFlow()

    private var activeAiJob: Job? = null
    private var lastFailedPrompt: String? = null

    val characterExpression: StateFlow<CharacterExpression> = combine(
        isListening,
        _isThinking,
        isSpeaking
    ) { listening, thinking, speaking ->
        when {
            speaking -> CharacterExpression.SPEAKING
            listening -> CharacterExpression.LISTENING
            thinking -> CharacterExpression.THINKING
            else -> CharacterExpression.IDLE
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CharacterExpression.IDLE)

    init {
        viewModelScope.launch {
            firestoreRepo.ensureProfileInitialized(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail
            )
            refreshDeviceEnergy()
        }
        viewModelScope.launch {
            WakeWordBus.wakeEvents.collect { transcript ->
                val cleaned = transcript.replace(Regex("hey\\s+maya", RegexOption.IGNORE_CASE), "").trim()
                if (cleaned.length >= 3) {
                    sendPrompt(cleaned, fromVoice = true)
                } else {
                    startVoiceListening()
                }
            }
        }
    }

    fun activeCharacter(): MayaCharacter {
        val profileChar = (profileState.value as? UiState.Success)?.data?.selectedCharacterId
        return MayaCharacter.fromId(profileChar ?: preferences.value.selectedCharacterId)
    }

    fun activeLanguage(): AssistantLanguage {
        val profileLang = (profileState.value as? UiState.Success)?.data?.preferredLanguage
        return AssistantLanguage.fromCode(profileLang ?: preferences.value.preferredLanguage)
    }

    fun activeDisplayName(): String {
        val profileName = (profileState.value as? UiState.Success)?.data?.displayName
        val prefName = preferences.value.customDisplayName
        return profileName?.takeIf { it.isNotBlank() }
            ?: prefName.takeIf { it.isNotBlank() }
            ?: initialDisplayName.ifBlank { "Friend" }
    }

    fun activeMood(): String {
        val profileMood = (profileState.value as? UiState.Success)?.data?.currentMood
        return profileMood?.takeIf { it.isNotBlank() } ?: preferences.value.currentMood
    }

    fun refreshDeviceEnergy() {
        _energyStatus.value = deviceExecutor.readDeviceEnergyStatus(aiReady = true)
    }

    fun refreshLocationAndWeather() {
        viewModelScope.launch {
            _weatherState.value = _weatherState.value.copy(isLoading = true, errorMessage = null)
            _weatherState.value = deviceExecutor.fetchLiveLocationAndWeather()
        }
    }

    fun selectCharacter(character: MayaCharacter) {
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(selectedCharacterId = character.id) }
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("selectedCharacterId" to character.id)
            )
            _statusBanner.value = "${character.displayName} is now active"
        }
    }

    fun previewCharacterVoice(character: MayaCharacter) {
        val lang = activeLanguage()
        val speed = preferences.value.speechRate.toFloat()
        voiceEngine.speak(character.sampleGreeting, character, lang, speed)
    }

    fun updateLanguage(language: AssistantLanguage) {
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(preferredLanguage = language.code) }
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("preferredLanguage" to language.code)
            )
        }
    }

    fun updateMood(mood: String) {
        val clean = mood.trim().ifBlank { "Focused" }.take(40)
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(currentMood = clean) }
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("currentMood" to clean)
            )
        }
    }

    fun updateDisplayName(name: String) {
        val clean = name.trim().ifBlank { "Friend" }.take(60)
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(customDisplayName = clean) }
            firestoreRepo.updateProfileFields(
                currentUserId,
                mapOf("displayName" to clean)
            )
            _statusBanner.value = "Profile name updated"
        }
    }

    fun updateVoiceEnabled(enabled: Boolean) {
        if (!enabled) voiceEngine.stop()
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(voiceEnabled = enabled) }
            firestoreRepo.updateProfileFields(currentUserId, mapOf("voiceEnabled" to enabled))
        }
    }

    fun updateHandsFreeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(handsFreeEnabled = enabled) }
            firestoreRepo.updateProfileFields(currentUserId, mapOf("handsFreeEnabled" to enabled))
        }
    }

    fun updateSpeechRate(rate: Double) {
        val clamped = rate.coerceIn(0.5, 2.0)
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(speechRate = clamped) }
            firestoreRepo.updateProfileFields(currentUserId, mapOf("speechRate" to clamped))
        }
    }

    fun updateWakeWordEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(wakeWordEnabled = enabled) }
            firestoreRepo.updateProfileFields(currentUserId, mapOf("wakeWordEnabled" to enabled))
        }
    }

    fun updateLowSpecFallback(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(lowSpec2dFallback = enabled) }
            firestoreRepo.updateProfileFields(currentUserId, mapOf("lowSpec2dFallback" to enabled))
        }
    }

    fun updateCloudBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.updatePreferences { it.copy(cloudBackupEnabled = enabled) }
            firestoreRepo.updateProfileFields(currentUserId, mapOf("cloudBackupEnabled" to enabled))
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun startVoiceListening() {
        // Stop speaking first so TTS audio doesn't trigger the mic
        voiceEngine.stop()
        speechEngine.startListening(
            language = activeLanguage(),
            onResult = { spokenText ->
                val lower = spokenText.lowercase()
                if ("stop maya" in lower || "maya stop" in lower || "ruko maya" in lower) {
                    stopMaya()
                    _statusBanner.value = "Maya stopped"
                } else {
                    sendPrompt(spokenText, fromVoice = true)
                }
            },
            onError = { err ->
                _statusBanner.value = err
            }
        )
    }

    fun stopMaya() {
        activeAiJob?.cancel()
        activeAiJob = null
        _isThinking.value = false
        _streamingReply.value = null
        speechEngine.stopListening()
        voiceEngine.stop()
    }

    fun sendPrompt(prompt: String, fromVoice: Boolean = false) {
        val clean = prompt.trim()
        if (clean.isBlank()) return

        if (clean.equals("stop maya", ignoreCase = true) || clean.equals("ruko maya", ignoreCase = true)) {
            stopMaya()
            return
        }

        _aiError.value = null
        lastFailedPrompt = clean
        activeAiJob?.cancel()

        val character = activeCharacter()
        val language = activeLanguage()
        val userName = activeDisplayName()
        val mood = activeMood()
        val memories = (memoriesState.value as? UiState.Success)?.data.orEmpty()
        val history = (messagesState.value as? UiState.Success)?.data.orEmpty()

        activeAiJob = viewModelScope.launch {
            _isThinking.value = true
            _streamingReply.value = ""

            firestoreRepo.addMessage(
                userId = currentUserId,
                sender = "user",
                characterId = character.id,
                text = clean
            )

            // Run structured task / command detection in parallel or ahead for action prompts
            val looksLikeCommand = listOf(
                "open ", "youtube", "google", "call ", "sms", "message ", "settings",
                "camera", "location", "weather", "plan ", "study", "padhat", "music"
            ).any { clean.contains(it, ignoreCase = true) }

            var taskSummary: String? = null
            if (looksLikeCommand) {
                val planResult = aiRepo.planTaskOrCommand(clean).getOrNull()
                if (planResult != null && planResult.isActionableTask) {
                    _activePlannedTask.value = planResult
                    taskSummary = "${planResult.taskTitle}: ${planResult.steps.joinToString(" -> ")}"
                    handlePlannedAction(planResult)
                }
            }

            try {
                var finalText = ""
                aiRepo.streamAssistantReply(
                    userPrompt = clean,
                    character = character,
                    language = language,
                    userName = userName,
                    mood = mood,
                    memories = memories,
                    recentMessages = history
                ).collect { partial ->
                    finalText = partial
                    _streamingReply.value = partial
                }

                _isThinking.value = false
                _streamingReply.value = null
                lastFailedPrompt = null

                firestoreRepo.addMessage(
                    userId = currentUserId,
                    sender = "assistant",
                    characterId = character.id,
                    text = finalText,
                    taskStepSummary = taskSummary
                )

                val shouldSpeak = preferences.value.voiceEnabled || fromVoice || preferences.value.handsFreeEnabled
                if (shouldSpeak) {
                    voiceEngine.speak(
                        text = finalText,
                        character = character,
                        language = language,
                        userSpeed = preferences.value.speechRate.toFloat(),
                        onComplete = {
                            if (preferences.value.handsFreeEnabled) {
                                viewModelScope.launch {
                                    delay(350L)
                                    startVoiceListening()
                                }
                            }
                        }
                    )
                }
            } catch (e: CancellationException) {
                _isThinking.value = false
                _streamingReply.value = null
                throw e
            } catch (e: Exception) {
                _isThinking.value = false
                _streamingReply.value = null
                _aiError.value = e.localizedMessage ?: "Failed to get response from Maya AI."
            }
        }
    }

    fun retryLastPrompt() {
        val prompt = lastFailedPrompt ?: return
        sendPrompt(prompt, fromVoice = false)
    }

    private suspend fun handlePlannedAction(plan: PlannedActionResult) {
        val status = if (plan.requiresConfirmation) "awaiting_confirmation" else "running"
        val taskId = firestoreRepo.createTask(
            userId = currentUserId,
            title = plan.taskTitle,
            steps = plan.steps,
            status = status,
            actionType = plan.actionType
        ).getOrNull()

        if (plan.requiresConfirmation) {
            _pendingSensitiveAction.value = PendingSensitiveAction(
                title = plan.taskTitle,
                description = "Confirm before Maya opens ${plan.actionType.uppercase()} for '${plan.targetQuery}'",
                actionType = plan.actionType,
                targetPayload = plan.targetQuery
            )
            return
        }

        val execResult: Result<String>? = when (plan.actionType) {
            "youtube" -> deviceExecutor.openYouTube(plan.targetQuery)
            "search" -> deviceExecutor.openGoogleSearch(plan.targetQuery)
            "open_settings" -> deviceExecutor.openSystemSettings(plan.targetQuery)
            "open_app" -> deviceExecutor.openAppByName(plan.targetQuery)
            else -> null
        }

        if (taskId != null && execResult != null) {
            firestoreRepo.updateTaskStatus(
                currentUserId,
                taskId,
                if (execResult.isSuccess) "completed" else "failed"
            )
        }
    }

    fun confirmSensitiveAction() {
        val pending = _pendingSensitiveAction.value ?: return
        _pendingSensitiveAction.value = null
        val res = when (pending.actionType) {
            "call" -> deviceExecutor.dialPhone(pending.targetPayload)
            "sms" -> deviceExecutor.composeSms("", pending.targetPayload)
            "open_settings" -> deviceExecutor.openSystemSettings(pending.targetPayload)
            "open_app" -> deviceExecutor.openAppByName(pending.targetPayload)
            else -> Result.success("Confirmed")
        }
        _statusBanner.value = res.getOrElse { it.localizedMessage ?: "Action could not be launched" }
    }

    fun dismissSensitiveAction() {
        _pendingSensitiveAction.value = null
    }

    fun dismissPlannedTask() {
        _activePlannedTask.value = null
    }

    fun executeDeviceShortcut(actionType: String, query: String = "") {
        when (actionType) {
            "call" -> _pendingSensitiveAction.value = PendingSensitiveAction(
                title = "Open Phone Dialer",
                description = "Confirm opening the Android Phone dialer?",
                actionType = "call",
                targetPayload = query
            )
            "sms" -> _pendingSensitiveAction.value = PendingSensitiveAction(
                title = "Compose SMS Message",
                description = "Confirm opening your Messages app?",
                actionType = "sms",
                targetPayload = query
            )
            "settings" -> _statusBanner.value = deviceExecutor.openSystemSettings(query)
                .getOrElse { it.localizedMessage }
            "youtube" -> _statusBanner.value = deviceExecutor.openYouTube(query)
                .getOrElse { it.localizedMessage }
            "search" -> _statusBanner.value = deviceExecutor.openGoogleSearch(query)
                .getOrElse { it.localizedMessage }
            "music" -> _statusBanner.value = deviceExecutor.openMusicPlayer()
                .getOrElse { it.localizedMessage }
            "nearby" -> _statusBanner.value = deviceExecutor.openNearbyInMaps(query)
                .getOrElse { it.localizedMessage }
        }
    }

    fun speakMessage(text: String) {
        voiceEngine.speak(
            text = text,
            character = activeCharacter(),
            language = activeLanguage(),
            userSpeed = preferences.value.speechRate.toFloat()
        )
    }

    fun toggleMessageFavourite(message: ChatMessageDoc) {
        viewModelScope.launch {
            val newFav = !message.favourite
            firestoreRepo.toggleMessageFavourite(currentUserId, message.id, newFav)
            if (newFav) {
                firestoreRepo.addMemory(
                    userId = currentUserId,
                    title = "Favourite from ${MayaCharacter.fromId(message.characterId).displayName}",
                    content = message.text,
                    category = "favourite",
                    favourite = true,
                    characterId = message.characterId
                )
            }
        }
    }

    fun saveMemory(
        title: String,
        content: String,
        category: String,
        favourite: Boolean = false
    ) {
        viewModelScope.launch {
            val res = firestoreRepo.addMemory(
                userId = currentUserId,
                title = title,
                content = content,
                category = category,
                favourite = favourite,
                characterId = activeCharacter().id
            )
            _statusBanner.value = if (res.isSuccess) "Saved to Memory" else "Failed to save memory"
        }
    }

    fun updateMemory(memory: MemoryDoc, title: String, content: String, category: String, favourite: Boolean) {
        viewModelScope.launch {
            firestoreRepo.updateMemory(currentUserId, memory.id, title, content, category, favourite)
        }
    }

    fun deleteMemory(memoryId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteMemory(currentUserId, memoryId)
        }
    }

    fun clearAllMemories() {
        viewModelScope.launch {
            firestoreRepo.clearAllMemories(currentUserId)
            _statusBanner.value = "All saved memories cleared"
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            firestoreRepo.clearChatHistory(currentUserId)
            _statusBanner.value = "Conversation history cleared"
        }
    }

    fun runTaskPlanner(goal: String) {
        if (goal.isBlank()) return
        viewModelScope.launch {
            _isThinking.value = true
            val result = aiRepo.planTaskOrCommand(goal)
            _isThinking.value = false
            result.onSuccess { plan ->
                _activePlannedTask.value = plan
                handlePlannedAction(plan)
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Task planning failed"
            }
        }
    }

    fun analyzeVisionImage(bitmap: Bitmap, prompt: String) {
        viewModelScope.launch {
            _visionLoading.value = true
            _visionError.value = null
            val res = aiRepo.analyzeImage(bitmap, prompt, activeCharacter())
            _visionLoading.value = false
            res.onSuccess { text ->
                _visionResult.value = text
                if (preferences.value.voiceEnabled) {
                    speakMessage(text)
                }
            }.onFailure { err ->
                _visionError.value = err.localizedMessage ?: "Vision analysis failed"
            }
        }
    }

    fun syncCloudBackupNow() {
        viewModelScope.launch {
            val res = firestoreRepo.syncToCloud(currentUserId)
            _statusBanner.value = if (res.isSuccess) {
                "Cloud backup synced with Firestore"
            } else {
                "Backup sync failed: ${res.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun exportBackupSummary() {
        viewModelScope.launch {
            val res = firestoreRepo.exportBackupJson(currentUserId)
            res.onSuccess { json ->
                _backupExportJson.value = json
            }.onFailure {
                _statusBanner.value = "Could not export backup"
            }
        }
    }

    fun dismissBackupExport() {
        _backupExportJson.value = null
    }

    fun shareMayaApp() {
        deviceExecutor.shareAppText(
            "Meet Maya AI — my futuristic 3D voice-first Android assistant with Hindi, English & Hinglish support!"
        )
    }

    override fun onCleared() {
        super.onCleared()
        activeAiJob?.cancel()
    }
}
