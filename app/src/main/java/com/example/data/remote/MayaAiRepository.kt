package com.example.data.remote

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.future.AiVisionAnalyzer
import com.example.domain.model.AssistantLanguage
import com.example.domain.model.ChatMessageDoc
import com.example.domain.model.MayaCharacter
import com.example.domain.model.MemoryDoc
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "MayaAiRepository"

data class PlannedActionResult(
    val isActionableTask: Boolean,
    val taskTitle: String,
    val actionType: String,
    val targetQuery: String,
    val requiresConfirmation: Boolean,
    val steps: List<String>
)

class MayaAiRepository : AiVisionAnalyzer {

    private val chatModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val taskPlannerSchema = Schema.obj(
        properties = mapOf(
            "isActionableTask" to Schema.boolean("True if the user asks to open an app, call, message, search, open settings, open camera, check location, or plan a multi-step study/daily task"),
            "taskTitle" to Schema.string("Short concise title for the task or plan"),
            "actionType" to Schema.enumeration(
                listOf("general", "open_app", "open_settings", "call", "sms", "youtube", "search", "camera", "location", "study"),
                description = "Category of Android device action or task"
            ),
            "targetQuery" to Schema.string("Target app name, phone number/contact, SMS message, YouTube query, Google search query, or topic"),
            "requiresConfirmation" to Schema.boolean("True if calling, sending SMS, or modifying system state"),
            "steps" to Schema.array(
                items = Schema.string(),
                description = "2 to 5 concise execution steps"
            )
        )
    )

    private val plannerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = taskPlannerSchema
            }
        )
    }

    fun streamAssistantReply(
        userPrompt: String,
        character: MayaCharacter,
        language: AssistantLanguage,
        userName: String,
        mood: String,
        memories: List<MemoryDoc>,
        recentMessages: List<ChatMessageDoc>
    ): Flow<String> = flow {
        val memoryContext = if (memories.isEmpty()) {
            "No saved personal memories yet."
        } else {
            memories.take(8).joinToString("\n") { "- ${it.title} (${it.category}): ${it.content}" }
        }

        val languageRule = when (language) {
            AssistantLanguage.ENGLISH -> "Reply in crisp, natural English."
            AssistantLanguage.HINDI -> "Reply in natural Hindi using Devanagari script."
            AssistantLanguage.HINGLISH -> "Reply in natural Hinglish or match the user's English/Hindi language seamlessly."
        }

        val systemInstructionText = buildString {
            appendLine(character.personalityPrompt)
            appendLine("User name: $userName. Current mood: $mood.")
            appendLine(languageRule)
            appendLine("Do not claim unlimited paid APIs. Do not output markdown clutter when speaking naturally; keep responses helpful and concise (2-5 sentences unless asked for detail).")
            appendLine("Relevant user memories:")
            appendLine(memoryContext)
        }

        val historyContents = recentMessages.takeLast(8).map { msg ->
            val role = if (msg.sender == "user") "user" else "model"
            content(role) { text(msg.text) }
        }

        val fullPromptContent = content("user") {
            text("[System Persona & Context]\n$systemInstructionText\n\n[User Request]\n$userPrompt")
        }

        val chat = chatModel.startChat(history = historyContents)
        val accumulated = StringBuilder()

        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(fullPromptContent).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Assistant returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Streaming timed out", e)
            throw IllegalStateException("Response timed out after 60 seconds. Please retry.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Streaming generation failed", e)
            throw e
        }
    }

    suspend fun planTaskOrCommand(userInput: String): Result<PlannedActionResult> {
        return try {
            val prompt = """
                Analyze this user request for an Android personal assistant:
                "$userInput"
                Classify whether it is an actionable Android device command or multi-step plan (open YouTube, search Google, open settings, call someone, send SMS, open camera, check location, study/padhat plan, or general multi-step task).
                Return clean JSON matching the schema.
            """.trimIndent()

            val response = withTimeout(45_000L) {
                plannerModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Task planner returned empty output.")
            val json = JSONObject(raw)
            val stepsJson = json.optJSONArray("steps")
            val stepsList = mutableListOf<String>()
            if (stepsJson != null) {
                for (i in 0 until stepsJson.length()) {
                    val s = stepsJson.optString(i)
                    if (s.isNotBlank()) stepsList.add(s)
                }
            }
            Result.success(
                PlannedActionResult(
                    isActionableTask = json.optBoolean("isActionableTask", false),
                    taskTitle = json.optString("taskTitle", userInput.take(80)),
                    actionType = json.optString("actionType", "general"),
                    targetQuery = json.optString("targetQuery", userInput),
                    requiresConfirmation = json.optBoolean("requiresConfirmation", false),
                    steps = stepsList.ifEmpty { listOf("Understand request", "Execute action", "Report result") }
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Task planning timed out", e)
            Result.failure(IllegalStateException("Task planning timed out.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Task planning failed", e)
            Result.failure(e)
        }
    }

    override suspend fun analyzeImage(
        bitmap: Bitmap,
        prompt: String,
        character: MayaCharacter
    ): Result<String> {
        return try {
            val safePrompt = prompt.ifBlank {
                "Describe what you see in this image clearly, extract any key text if visible, and offer helpful next steps."
            }
            val response = withTimeout(60_000L) {
                chatModel.generateContent(
                    content {
                        text("${character.personalityPrompt}\nUser vision question: $safePrompt")
                        image(bitmap)
                    }
                )
            }
            val text = response.text
            if (text.isNullOrBlank()) {
                Result.failure(IllegalStateException("Vision analysis returned an empty response."))
            } else {
                Result.success(text)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Vision timed out", e)
            Result.failure(IllegalStateException("Vision analysis timed out after 60 seconds.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Vision analysis failed", e)
            Result.failure(e)
        }
    }
}
