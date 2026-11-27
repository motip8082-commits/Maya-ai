package com.example.domain.model

enum class AssistantLanguage(
    val code: String,
    val label: String,
    val speechLocaleTag: String
) {
    ENGLISH("en", "English", "en-IN"),
    HINDI("hi", "हिन्दी (Hindi)", "hi-IN"),
    HINGLISH("hinglish", "Hinglish (Mix)", "en-IN");

    companion object {
        fun fromCode(code: String?): AssistantLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HINGLISH
    }
}

enum class CharacterExpression {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    HAPPY
}

data class DeviceEnergyStatus(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val aiReady: Boolean,
    val statusText: String
)

data class WeatherSnapshot(
    val locationName: String = "Location not set",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val temperatureC: Double? = null,
    val humidityPercent: Int? = null,
    val windSpeedKmh: Double? = null,
    val conditionLabel: String = "Tap to enable location",
    val isAvailable: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class TaskPlanStep(
    val description: String,
    val completed: Boolean = false
)

data class PendingSensitiveAction(
    val title: String,
    val description: String,
    val actionType: String,
    val targetPayload: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
