package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Friend",
    val email: String? = null,
    val selectedCharacterId: String = "maya",
    val preferredLanguage: String = "hinglish",
    val voiceEnabled: Boolean = true,
    val handsFreeEnabled: Boolean = false,
    val speechRate: Double = 1.0,
    val wakeWordEnabled: Boolean = false,
    val lowSpec2dFallback: Boolean = false,
    val currentMood: String = "Focused",
    val cloudBackupEnabled: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val map = mutableMapOf<String, Any?>(
            "userId" to uid,
            "displayName" to displayName.trim().ifBlank { "Friend" }.take(60),
            "email" to email?.take(120)?.takeIf { it.isNotBlank() },
            "selectedCharacterId" to MayaCharacter.fromId(selectedCharacterId).id,
            "preferredLanguage" to AssistantLanguage.fromCode(preferredLanguage).code,
            "voiceEnabled" to voiceEnabled,
            "handsFreeEnabled" to handsFreeEnabled,
            "speechRate" to speechRate.coerceIn(0.5, 2.0),
            "wakeWordEnabled" to wakeWordEnabled,
            "lowSpec2dFallback" to lowSpec2dFallback,
            "currentMood" to currentMood.trim().ifBlank { "Focused" }.take(40),
            "cloudBackupEnabled" to cloudBackupEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class MemoryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "note",
    val favourite: Boolean = false,
    val characterId: String = "maya",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.trim().ifBlank { "Memory" }.take(120),
        "content" to content.trim().ifBlank { "Saved note" }.take(2000),
        "category" to normalizeCategory(category),
        "favourite" to favourite,
        "characterId" to MayaCharacter.fromId(characterId).id,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        val ALLOWED_CATEGORIES = listOf("personal", "preference", "fact", "favourite", "note", "journal")
        fun normalizeCategory(raw: String): String =
            if (raw in ALLOWED_CATEGORIES) raw else "note"
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sender: String = "user",
    val characterId: String = "maya",
    val text: String = "",
    val favourite: Boolean = false,
    val taskStepSummary: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val safeSender = if (sender in listOf("user", "assistant")) sender else "user"
        val map = mutableMapOf<String, Any?>(
            "userId" to uid,
            "sender" to safeSender,
            "characterId" to MayaCharacter.fromId(characterId).id,
            "text" to text.trim().ifBlank { "..." }.take(4000),
            "favourite" to favourite,
            "taskStepSummary" to taskStepSummary?.trim()?.take(1000)?.takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class AssistantTaskDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val steps: List<String> = emptyList(),
    val status: String = "pending",
    val actionType: String = "general",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.trim().ifBlank { "Task" }.take(160),
        "steps" to steps.take(12).map { it.take(200) },
        "status" to normalizeStatus(status),
        "actionType" to normalizeActionType(actionType),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        val ALLOWED_STATUSES = listOf("pending", "running", "awaiting_confirmation", "completed", "failed")
        val ALLOWED_ACTIONS = listOf("general", "open_app", "open_settings", "call", "sms", "youtube", "search", "camera", "location", "study")
        fun normalizeStatus(raw: String): String = if (raw in ALLOWED_STATUSES) raw else "pending"
        fun normalizeActionType(raw: String): String = if (raw in ALLOWED_ACTIONS) raw else "general"
    }
}
