package com.example.domain.future

import android.graphics.Bitmap
import com.example.domain.model.CharacterExpression
import com.example.domain.model.MayaCharacter

/**
 * Future Feature A — Advanced 3D Maya Renderer Interface.
 * Ready for future Filament / SceneView / Unity / WebGL GLB rig drop-in
 * without modifying ViewModels or Compose screens.
 */
interface Character3DRenderer {
    val supportsFull3D: Boolean
    fun setCharacter(character: MayaCharacter)
    fun setExpression(expression: CharacterExpression)
    fun updateLipSyncIntensity(intensity: Float)
    fun setEnvironmentTheme(themeId: String)
}

/**
 * Future Feature B — Smart Personal Assistant (Calendar, Alarms, Reminders).
 */
interface SmartProductivityPlanner {
    suspend fun scheduleReminder(title: String, triggerEpochMs: Long): Result<Unit>
    suspend fun createCalendarNote(title: String, details: String): Result<Unit>
}

/**
 * Future Feature C — AI Vision Analyzer Interface.
 */
interface AiVisionAnalyzer {
    suspend fun analyzeImage(bitmap: Bitmap, prompt: String, character: MayaCharacter): Result<String>
}

/**
 * Future Feature D — Provider-agnostic Smart Home Controller.
 */
interface SmartHomeController {
    suspend fun listDevices(): List<SmartHomeDevice>
    suspend fun toggleDevice(deviceId: String, turnOn: Boolean): Result<Unit>
}

data class SmartHomeDevice(
    val id: String,
    val name: String,
    val room: String,
    val poweredOn: Boolean
)

/**
 * Future Feature F — Optional Offline LLM Provider.
 * Models must only be downloaded with explicit user consent.
 */
interface OfflineLlmProvider {
    val isModelDownloaded: Boolean
    suspend fun generateOfflineReply(prompt: String): Result<String>
}

/**
 * Future Feature H — Consent-based Encrypted Cloud Backup & Migration.
 */
interface EncryptedCloudBackupService {
    suspend fun exportBackupJson(userId: String): Result<String>
    suspend fun syncToCloud(userId: String): Result<Unit>
}
