package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "local_memories")
data class LocalMemoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val content: String,
    val category: String,
    val favourite: Boolean,
    val characterId: String,
    val updatedAtMs: Long
)

@Entity(tableName = "local_messages")
data class LocalMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val sender: String,
    val characterId: String,
    val text: String,
    val favourite: Boolean,
    val taskStepSummary: String?,
    val createdAtMs: Long
)

@Entity(tableName = "local_tasks")
data class LocalTaskEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val stepsJoined: String,
    val status: String,
    val actionType: String,
    val updatedAtMs: Long
)

@Dao
interface MayaLocalDao {
    @Query("SELECT * FROM local_memories WHERE userId = :uid ORDER BY updatedAtMs DESC")
    fun observeMemories(uid: String): Flow<List<LocalMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemories(items: List<LocalMemoryEntity>)

    @Query("DELETE FROM local_memories WHERE userId = :uid AND id = :id")
    suspend fun deleteMemory(uid: String, id: String)

    @Query("DELETE FROM local_memories WHERE userId = :uid")
    suspend fun clearMemories(uid: String)

    @Query("SELECT * FROM local_messages WHERE userId = :uid ORDER BY createdAtMs ASC")
    fun observeMessages(uid: String): Flow<List<LocalMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(items: List<LocalMessageEntity>)

    @Query("DELETE FROM local_messages WHERE userId = :uid")
    suspend fun clearMessages(uid: String)

    @Query("SELECT * FROM local_tasks WHERE userId = :uid ORDER BY updatedAtMs DESC")
    fun observeTasks(uid: String): Flow<List<LocalTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(items: List<LocalTaskEntity>)
}

@Database(
    entities = [LocalMemoryEntity::class, LocalMessageEntity::class, LocalTaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MayaLocalDatabase : RoomDatabase() {
    abstract fun dao(): MayaLocalDao

    companion object {
        @Volatile
        private var INSTANCE: MayaLocalDatabase? = null

        fun getInstance(context: Context): MayaLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MayaLocalDatabase::class.java,
                    "maya_local_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
