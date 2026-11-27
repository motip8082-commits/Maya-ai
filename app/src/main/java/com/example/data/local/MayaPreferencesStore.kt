package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mayaDataStore by preferencesDataStore(name = "maya_prefs")

data class LocalAppPreferences(
    val selectedCharacterId: String = "maya",
    val preferredLanguage: String = "hinglish",
    val voiceEnabled: Boolean = true,
    val handsFreeEnabled: Boolean = false,
    val speechRate: Double = 1.0,
    val wakeWordEnabled: Boolean = false,
    val lowSpec2dFallback: Boolean = false,
    val currentMood: String = "Focused",
    val cloudBackupEnabled: Boolean = true,
    val customDisplayName: String = ""
)

class MayaPreferencesStore(private val context: Context) {

    private object Keys {
        val CHARACTER_ID = stringPreferencesKey("selected_character_id")
        val LANGUAGE = stringPreferencesKey("preferred_language")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val HANDS_FREE = booleanPreferencesKey("hands_free_enabled")
        val SPEECH_RATE = doublePreferencesKey("speech_rate")
        val WAKE_WORD = booleanPreferencesKey("wake_word_enabled")
        val LOW_SPEC_FALLBACK = booleanPreferencesKey("low_spec_2d_fallback")
        val CURRENT_MOOD = stringPreferencesKey("current_mood")
        val CLOUD_BACKUP = booleanPreferencesKey("cloud_backup_enabled")
        val DISPLAY_NAME = stringPreferencesKey("custom_display_name")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = context.mayaDataStore.data.map { prefs ->
        LocalAppPreferences(
            selectedCharacterId = prefs[Keys.CHARACTER_ID] ?: "maya",
            preferredLanguage = prefs[Keys.LANGUAGE] ?: "hinglish",
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            handsFreeEnabled = prefs[Keys.HANDS_FREE] ?: false,
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0,
            wakeWordEnabled = prefs[Keys.WAKE_WORD] ?: false,
            lowSpec2dFallback = prefs[Keys.LOW_SPEC_FALLBACK] ?: false,
            currentMood = prefs[Keys.CURRENT_MOOD] ?: "Focused",
            cloudBackupEnabled = prefs[Keys.CLOUD_BACKUP] ?: true,
            customDisplayName = prefs[Keys.DISPLAY_NAME] ?: ""
        )
    }

    suspend fun updatePreferences(transform: (LocalAppPreferences) -> LocalAppPreferences) {
        context.mayaDataStore.edit { prefs ->
            val current = LocalAppPreferences(
                selectedCharacterId = prefs[Keys.CHARACTER_ID] ?: "maya",
                preferredLanguage = prefs[Keys.LANGUAGE] ?: "hinglish",
                voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
                handsFreeEnabled = prefs[Keys.HANDS_FREE] ?: false,
                speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0,
                wakeWordEnabled = prefs[Keys.WAKE_WORD] ?: false,
                lowSpec2dFallback = prefs[Keys.LOW_SPEC_FALLBACK] ?: false,
                currentMood = prefs[Keys.CURRENT_MOOD] ?: "Focused",
                cloudBackupEnabled = prefs[Keys.CLOUD_BACKUP] ?: true,
                customDisplayName = prefs[Keys.DISPLAY_NAME] ?: ""
            )
            val updated = transform(current)
            prefs[Keys.CHARACTER_ID] = updated.selectedCharacterId
            prefs[Keys.LANGUAGE] = updated.preferredLanguage
            prefs[Keys.VOICE_ENABLED] = updated.voiceEnabled
            prefs[Keys.HANDS_FREE] = updated.handsFreeEnabled
            prefs[Keys.SPEECH_RATE] = updated.speechRate
            prefs[Keys.WAKE_WORD] = updated.wakeWordEnabled
            prefs[Keys.LOW_SPEC_FALLBACK] = updated.lowSpec2dFallback
            prefs[Keys.CURRENT_MOOD] = updated.currentMood
            prefs[Keys.CLOUD_BACKUP] = updated.cloudBackupEnabled
            prefs[Keys.DISPLAY_NAME] = updated.customDisplayName
        }
    }
}
