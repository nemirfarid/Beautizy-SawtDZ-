package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "audio_history")
data class AudioHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalScript: String,
    val normalizedScript: String,
    val voiceStyleId: String,
    val authorizedVoiceId: Long?,
    val authorizedVoiceName: String?,
    val engineName: String,
    val isSystemPreview: Boolean,
    val isScriptOnly: Boolean,
    val audioFilePath: String?,
    val durationMs: Long,
    val speed: Float,
    val pauseModeId: String,
    val expressiveness: Float,
    val sampleRate: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "authorized_voices")
data class AuthorizedVoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val voiceStyleId: String,
    val backendSpeakerId: String,
    val referenceAudioUri: String?,
    val referenceAudioLabel: String?,
    val licenseOrConsentNote: String,
    val consentConfirmedAt: Long,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface AudioHistoryDao {
    @Query("SELECT * FROM audio_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AudioHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AudioHistoryEntity): Long

    @Query("DELETE FROM audio_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM audio_history")
    suspend fun clearAll()
}

@Dao
interface AuthorizedVoiceDao {
    @Query("SELECT * FROM authorized_voices ORDER BY isActive DESC, createdAt DESC")
    fun observeAll(): Flow<List<AuthorizedVoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(voice: AuthorizedVoiceEntity): Long

    @Query("UPDATE authorized_voices SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE authorized_voices SET isActive = 1 WHERE id = :id")
    suspend fun setActiveById(id: Long)

    @Query("DELETE FROM authorized_voices WHERE id = :id")
    suspend fun deleteById(id: Long)
}
