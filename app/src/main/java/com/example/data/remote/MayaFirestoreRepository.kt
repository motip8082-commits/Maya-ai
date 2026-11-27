package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.LocalMemoryEntity
import com.example.data.local.LocalMessageEntity
import com.example.data.local.LocalTaskEntity
import com.example.data.local.MayaLocalDatabase
import com.example.domain.future.EncryptedCloudBackupService
import com.example.domain.model.AssistantLanguage
import com.example.domain.model.AssistantTaskDoc
import com.example.domain.model.ChatMessageDoc
import com.example.domain.model.MayaCharacter
import com.example.domain.model.MemoryDoc
import com.example.domain.model.UserProfileDoc
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class MayaFirestoreRepository(
    private val db: FirebaseFirestore,
    private val localDb: MayaLocalDatabase,
    private val auth: FirebaseAuth = Firebase.auth
) : EncryptedCloudBackupService {

    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDb = MayaLocalDatabase.getInstance(context.applicationContext)
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val initial = UserProfileDoc(
                    userId = uid,
                    displayName = displayName.ifBlank { "Friend" }.take(60),
                    email = email?.take(120)
                )
                docRef.set(initial.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(
        userId: String,
        fields: Map<String, Any>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeUpdates = fields.toMutableMap()
            safeUpdates["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(uid).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMemories(userId: String): Flow<List<MemoryDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/memories"
        emitAll(
            db.collection("users").document(uid).collection("memories")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        MemoryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    localDb.dao().upsertMemories(
                        items.map {
                            LocalMemoryEntity(
                                id = it.id,
                                userId = uid,
                                title = it.title,
                                content = it.content,
                                category = it.category,
                                favourite = it.favourite,
                                characterId = it.characterId,
                                updatedAtMs = it.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    )
                    items
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addMemory(
        userId: String,
        title: String,
        content: String,
        category: String,
        favourite: Boolean,
        characterId: String
    ): Result<String> {
        var path = "users/$userId/memories"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(title.trim().isNotEmpty()) { "Memory title cannot be empty." }
            require(content.trim().isNotEmpty()) { "Memory content cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("memories").document()
            path = docRef.path
            val doc = MemoryDoc(
                userId = uid,
                title = title.trim().take(120),
                content = content.trim().take(2000),
                category = MemoryDoc.normalizeCategory(category),
                favourite = favourite,
                characterId = MayaCharacter.fromId(characterId).id
            )
            docRef.set(doc.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemory(
        userId: String,
        memoryId: String,
        title: String,
        content: String,
        category: String,
        favourite: Boolean
    ): Result<Unit> {
        val path = "users/$userId/memories/$memoryId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(memoryId.isNotBlank()) { "Memory ID required." }
            db.collection("users").document(uid).collection("memories").document(memoryId)
                .update(
                    mapOf(
                        "title" to title.trim().ifBlank { "Memory" }.take(120),
                        "content" to content.trim().ifBlank { "Updated" }.take(2000),
                        "category" to MemoryDoc.normalizeCategory(category),
                        "favourite" to favourite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(userId: String, memoryId: String): Result<Unit> {
        val path = "users/$userId/memories/$memoryId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid).collection("memories").document(memoryId)
                .delete().await()
            localDb.dao().deleteMemory(uid, memoryId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllMemories(userId: String): Result<Unit> {
        val path = "users/$userId/memories"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val snapshot = db.collection("users").document(uid).collection("memories").get().await()
            for (doc in snapshot.documents) {
                doc.reference.delete().await()
            }
            localDb.dao().clearMemories(uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeMessages(userId: String): Flow<List<ChatMessageDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/messages"
        emitAll(
            db.collection("users").document(uid).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(100)
                .snapshots()
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        ChatMessageDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    localDb.dao().upsertMessages(
                        items.map {
                            LocalMessageEntity(
                                id = it.id,
                                userId = uid,
                                sender = it.sender,
                                characterId = it.characterId,
                                text = it.text,
                                favourite = it.favourite,
                                taskStepSummary = it.taskStepSummary,
                                createdAtMs = it.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    )
                    items
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addMessage(
        userId: String,
        sender: String,
        characterId: String,
        text: String,
        taskStepSummary: String? = null
    ): Result<String> {
        var path = "users/$userId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid).collection("messages").document()
            path = docRef.path
            val msg = ChatMessageDoc(
                userId = uid,
                sender = sender,
                characterId = MayaCharacter.fromId(characterId).id,
                text = text.trim().ifBlank { "..." }.take(4000),
                favourite = false,
                taskStepSummary = taskStepSummary?.take(1000)
            )
            docRef.set(msg.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMessageFavourite(
        userId: String,
        messageId: String,
        favourite: Boolean
    ): Result<Unit> {
        val path = "users/$userId/messages/$messageId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid).collection("messages").document(messageId)
                .update(
                    mapOf(
                        "favourite" to favourite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val path = "users/$userId/messages"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val snapshot = db.collection("users").document(uid).collection("messages").get().await()
            for (doc in snapshot.documents) {
                doc.reference.delete().await()
            }
            localDb.dao().clearMessages(uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeTasks(userId: String): Flow<List<AssistantTaskDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/tasks"
        emitAll(
            db.collection("users").document(uid).collection("tasks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        AssistantTaskDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    localDb.dao().upsertTasks(
                        items.map {
                            LocalTaskEntity(
                                id = it.id,
                                userId = uid,
                                title = it.title,
                                stepsJoined = it.steps.joinToString("\n"),
                                status = it.status,
                                actionType = it.actionType,
                                updatedAtMs = it.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    )
                    items
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createTask(
        userId: String,
        title: String,
        steps: List<String>,
        status: String,
        actionType: String
    ): Result<String> {
        var path = "users/$userId/tasks"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid).collection("tasks").document()
            path = docRef.path
            val task = AssistantTaskDoc(
                userId = uid,
                title = title.trim().ifBlank { "Task" }.take(160),
                steps = steps.take(12).map { it.take(200) },
                status = AssistantTaskDoc.normalizeStatus(status),
                actionType = AssistantTaskDoc.normalizeActionType(actionType)
            )
            docRef.set(task.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(
        userId: String,
        taskId: String,
        status: String
    ): Result<Unit> {
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid).collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "status" to AssistantTaskDoc.normalizeStatus(status),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun exportBackupJson(userId: String): Result<String> {
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val profile = db.collection("users").document(uid).get().await()
            val memories = db.collection("users").document(uid).collection("memories").get().await()
            val tasks = db.collection("users").document(uid).collection("tasks").get().await()

            val root = JSONObject().apply {
                put("exportedAt", System.currentTimeMillis())
                put("userId", uid)
                put("profile", JSONObject(profile.data ?: emptyMap<String, Any>()))
                put("memoriesCount", memories.size())
                put("tasksCount", tasks.size())
                put("memories", JSONArray(memories.documents.map { JSONObject(it.data ?: emptyMap<String, Any>()) }))
            }
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncToCloud(userId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid)
                .update("updatedAt", FieldValue.serverTimestamp())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }
    }

    fun observeLocalMemories(userId: String): Flow<List<LocalMemoryEntity>> =
        localDb.dao().observeMemories(userId)

    fun buildLanguageInstruction(language: AssistantLanguage): String = when (language) {
        AssistantLanguage.ENGLISH -> "Respond clearly in natural English."
        AssistantLanguage.HINDI -> "Respond naturally in Hindi (Devanagari script)."
        AssistantLanguage.HINGLISH -> "Respond naturally in conversational Hinglish (or match the user's English/Hindi mix)."
    }
}
