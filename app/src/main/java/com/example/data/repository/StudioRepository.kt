package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.audio.SystemPreviewSynthesizer
import com.example.data.audio.WavInspector
import com.example.data.local.AudioHistoryDao
import com.example.data.local.AudioHistoryEntity
import com.example.data.local.AuthorizedVoiceDao
import com.example.data.local.AuthorizedVoiceEntity
import com.example.data.local.EnginePreferencesStore
import com.example.data.remote.TtsBackendClient
import com.example.data.tts.HadraOnDeviceEngine
import com.example.data.remote.TtsSynthRequest
import com.example.data.remote.TtsSynthResult
import com.example.domain.model.BackendAdapter
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.EngineConfig
import com.example.domain.model.PauseMode
import com.example.domain.model.VoiceStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudioRepository(
    private val context: Context,
    private val historyDao: AudioHistoryDao,
    private val voiceDao: AuthorizedVoiceDao,
    private val prefsStore: EnginePreferencesStore,
    private val backendClient: TtsBackendClient,
    private val systemSynthesizer: SystemPreviewSynthesizer
) {
    val historyFlow: Flow<List<AudioHistoryEntity>> = historyDao.observeAll()
    val authorizedVoicesFlow: Flow<List<AuthorizedVoiceEntity>> = voiceDao.observeAll()
    val engineConfigFlow: Flow<EngineConfig> = prefsStore.configFlow

    private val audioDir: File
        get() = File(context.filesDir, "audio").apply { mkdirs() }

    suspend fun saveEngineConfig(
        endpointUrl: String,
        bearerToken: String,
        adapter: BackendAdapter,
        selectedModelId: String
    ) {
        prefsStore.saveConfig(endpointUrl, bearerToken, adapter, selectedModelId)
    }

    suspend fun testConnection(config: EngineConfig): ConnectionStatus {
        val status = backendClient.testConnection(config)
        if (status is ConnectionStatus.Connected) {
            prefsStore.updateConnectionMetrics(status.engineName, status.latencyMs)
        }
        return status
    }

    suspend fun synthesizeWithBackend(
        config: EngineConfig,
        originalScript: String,
        normalizedScript: String,
        style: VoiceStyle,
        speed: Float,
        pauseMode: PauseMode,
        expressiveness: Float,
        activeVoice: AuthorizedVoiceEntity?
    ): Result<AudioHistoryEntity> {
        val outputFile = createOutputWavFile("daridja")
        val refBytes = activeVoice?.referenceAudioUri?.let { readUriBytesSafe(it) }

        val synthResult = if (
            config.selectedModelId == HadraOnDeviceEngine.MODEL_ID &&
            config.endpointUrl.isBlank()
        ) {
            runCatching {
                val localEngine = HadraOnDeviceEngine(context)
                localEngine.installModel()
                localEngine.synthesize(
                    text = normalizedScript,
                    output = outputFile,
                    speed = speed
                )
                TtsSynthResult.Success(outputFile, "Hadra-TTS Piper Darja · local/offline")
            }.getOrElse { error ->
                TtsSynthResult.Error(error.localizedMessage ?: "Erreur moteur Hadra local.")
            }
        } else {
            backendClient.synthesize(
                config = config,
                request = TtsSynthRequest(
                    text = normalizedScript,
                    style = style,
                    speed = speed,
                    pauseMode = pauseMode,
                    expressiveness = expressiveness,
                    modelId = config.selectedModelId,
                    voiceId = activeVoice?.backendSpeakerId?.ifBlank { null },
                    referenceAudioBytes = refBytes
                ),
                outputFile = outputFile
            )
        }

        return when (synthResult) {
            is TtsSynthResult.Success -> {
                val wav = withContext(Dispatchers.IO) { WavInspector.inspect(synthResult.audioFile) }
                val entity = AudioHistoryEntity(
                    title = buildSpotTitle(normalizedScript),
                    originalScript = originalScript,
                    normalizedScript = normalizedScript,
                    voiceStyleId = style.id,
                    authorizedVoiceId = activeVoice?.id,
                    authorizedVoiceName = activeVoice?.name,
                    engineName = synthResult.engineLabel,
                    isSystemPreview = false,
                    isScriptOnly = false,
                    audioFilePath = synthResult.audioFile.absolutePath,
                    durationMs = wav.durationMs,
                    speed = speed,
                    pauseModeId = pauseMode.id,
                    expressiveness = expressiveness,
                    sampleRate = if (wav.sampleRate > 0) wav.sampleRate else 22050
                )
                val insertedId = historyDao.insert(entity)
                Result.success(entity.copy(id = insertedId))
            }
            is TtsSynthResult.Error -> {
                runCatching { if (outputFile.exists()) outputFile.delete() }
                Result.failure(IllegalStateException(synthResult.message))
            }
        }
    }

    suspend fun synthesizeSystemPreview(
        originalScript: String,
        normalizedScript: String,
        style: VoiceStyle,
        speed: Float,
        pauseMode: PauseMode,
        expressiveness: Float,
        activeVoice: AuthorizedVoiceEntity?
    ): Result<AudioHistoryEntity> {
        val outputFile = createOutputWavFile("apercu_systeme")
        return when (
            val res = systemSynthesizer.synthesizeToWav(
                text = normalizedScript,
                outputFile = outputFile,
                style = style,
                speed = speed
            )
        ) {
            is SystemPreviewSynthesizer.Result.Success -> {
                val wav = withContext(Dispatchers.IO) { WavInspector.inspect(res.file) }
                val entity = AudioHistoryEntity(
                    title = buildSpotTitle(normalizedScript),
                    originalScript = originalScript,
                    normalizedScript = normalizedScript,
                    voiceStyleId = style.id,
                    authorizedVoiceId = activeVoice?.id,
                    authorizedVoiceName = activeVoice?.name,
                    engineName = "Aperçu système (${res.localeLabel}) · non-Daridja",
                    isSystemPreview = true,
                    isScriptOnly = false,
                    audioFilePath = res.file.absolutePath,
                    durationMs = wav.durationMs,
                    speed = speed,
                    pauseModeId = pauseMode.id,
                    expressiveness = expressiveness,
                    sampleRate = if (wav.sampleRate > 0) wav.sampleRate else 22050
                )
                val insertedId = historyDao.insert(entity)
                Result.success(entity.copy(id = insertedId))
            }
            is SystemPreviewSynthesizer.Result.Failure -> {
                runCatching { if (outputFile.exists()) outputFile.delete() }
                Result.failure(IllegalStateException(res.reason))
            }
        }
    }

    suspend fun saveScriptOnly(
        originalScript: String,
        normalizedScript: String,
        style: VoiceStyle,
        speed: Float,
        pauseMode: PauseMode,
        expressiveness: Float
    ) {
        val entity = AudioHistoryEntity(
            title = buildSpotTitle(normalizedScript),
            originalScript = originalScript,
            normalizedScript = normalizedScript,
            voiceStyleId = style.id,
            authorizedVoiceId = null,
            authorizedVoiceName = null,
            engineName = "Script sauvegardé",
            isSystemPreview = false,
            isScriptOnly = true,
            audioFilePath = null,
            durationMs = 0L,
            speed = speed,
            pauseModeId = pauseMode.id,
            expressiveness = expressiveness,
            sampleRate = 0
        )
        historyDao.insert(entity)
    }

    suspend fun deleteHistoryItem(item: AudioHistoryEntity) {
        historyDao.deleteById(item.id)
        item.audioFilePath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching { File(path).takeIf { it.exists() }?.delete() }
            }
        }
    }

    suspend fun addAuthorizedVoice(
        name: String,
        style: VoiceStyle,
        backendSpeakerId: String,
        referenceAudioUri: String?,
        referenceAudioLabel: String?,
        consentNote: String,
        setAsActive: Boolean = true
    ): Long {
        if (setAsActive) {
            voiceDao.clearActiveFlags()
        }
        return voiceDao.insert(
            AuthorizedVoiceEntity(
                name = name.trim(),
                voiceStyleId = style.id,
                backendSpeakerId = backendSpeakerId.trim(),
                referenceAudioUri = referenceAudioUri,
                referenceAudioLabel = referenceAudioLabel,
                licenseOrConsentNote = consentNote.trim(),
                consentConfirmedAt = System.currentTimeMillis(),
                isActive = setAsActive
            )
        )
    }

    suspend fun setActiveVoice(voiceId: Long?) {
        voiceDao.clearActiveFlags()
        if (voiceId != null) {
            voiceDao.setActiveById(voiceId)
        }
    }

    suspend fun deleteAuthorizedVoice(voiceId: Long) {
        voiceDao.deleteById(voiceId)
    }

    suspend fun exportWavToUri(sourcePath: String, destinationUri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val src = File(sourcePath)
                require(src.exists() && src.length() > 0L) { "Fichier WAV source introuvable." }
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    FileInputStream(src).use { input ->
                        input.copyTo(out)
                    }
                } ?: error("Impossible d'ouvrir la destination d'export.")
                Unit
            }
        }

    fun buildShareWavIntent(sourcePath: String, title: String): Intent? {
        val file = File(sourcePath)
        if (!file.exists()) return null
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "BEAUTIZY SAWT AI — $title")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun inspectWavPeaks(filePath: String): List<Float> {
        return WavInspector.inspect(File(filePath)).waveformPeaks
    }

    private fun createOutputWavFile(prefix: String): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(audioDir, "beautizy_${prefix}_${stamp}.wav")
    }

    private fun buildSpotTitle(script: String): String {
        val firstLine = script.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        return if (firstLine.length > 42) firstLine.take(40) + "…" else firstLine.ifEmpty { "Spot BEAUTIZY" }
    }

    private suspend fun readUriBytesSafe(rawUri: String): ByteArray? = withContext(Dispatchers.IO) {
        runCatching {
            val uri = Uri.parse(rawUri)
            // Limit reference clip payload to 5 MB for safety
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                if (bytes.size <= 5 * 1024 * 1024) bytes else null
            }
        }.getOrNull()
    }
}
