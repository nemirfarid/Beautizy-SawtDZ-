package com.example.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class PlayerUiState(
    val activeAudioId: Long? = null,
    val activeFilePath: String? = null,
    val activeTitle: String = "",
    val activeEngineName: String = "",
    val isSystemPreview: Boolean = false,
    val sampleRate: Int = 22050,
    val waveformPeaks: List<Float> = emptyList(),
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val error: String? = null
)

class StudioAudioPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    fun loadAndPlay(
        audioId: Long?,
        filePath: String,
        title: String,
        engineName: String,
        isSystemPreview: Boolean,
        sampleRate: Int,
        fallbackDurationMs: Long,
        waveformPeaks: List<Float>,
        autoPlay: Boolean = true
    ) {
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    error = "Fichier audio introuvable sur l'appareil."
                )
            }
            return
        }

        // If same file is already loaded and only toggled
        if (_state.value.activeFilePath == filePath && mediaPlayer != null) {
            if (autoPlay && !_state.value.isPlaying) {
                play()
            } else if (!autoPlay) {
                pause()
            }
            return
        }

        releasePlayerOnly()

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    progressJob?.cancel()
                    _state.update { state ->
                        state.copy(
                            isPlaying = false,
                            currentPositionMs = state.durationMs
                        )
                    }
                }
                setOnErrorListener { _, _, _ ->
                    progressJob?.cancel()
                    _state.update { state ->
                        state.copy(
                            isPlaying = false,
                            error = "Impossible de lire ce fichier WAV."
                        )
                    }
                    true
                }
            }
            mediaPlayer = mp
            val duration = mp.duration.toLong().takeIf { it > 0L } ?: fallbackDurationMs
            applyPlaybackSpeedInternal(_state.value.playbackSpeed)

            _state.value = PlayerUiState(
                activeAudioId = audioId,
                activeFilePath = filePath,
                activeTitle = title,
                activeEngineName = engineName,
                isSystemPreview = isSystemPreview,
                sampleRate = sampleRate,
                waveformPeaks = waveformPeaks,
                isPlaying = false,
                currentPositionMs = 0L,
                durationMs = duration,
                playbackSpeed = _state.value.playbackSpeed,
                error = null
            )

            if (autoPlay) {
                play()
            }
        } catch (e: Exception) {
            releasePlayerOnly()
            _state.update {
                it.copy(
                    isPlaying = false,
                    error = "Erreur de chargement audio : ${e.localizedMessage ?: "format non pris en charge"}"
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (mp.isPlaying) {
            pause()
        } else {
            if (_state.value.currentPositionMs >= _state.value.durationMs - 80L) {
                mp.seekTo(0)
            }
            play()
        }
    }

    fun play() {
        val mp = mediaPlayer ?: return
        runCatching {
            mp.start()
            _state.update { it.copy(isPlaying = true, error = null) }
            startProgressPolling()
        }
    }

    fun pause() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) mp.pause()
            progressJob?.cancel()
            _state.update {
                it.copy(
                    isPlaying = false,
                    currentPositionMs = mp.currentPosition.toLong()
                )
            }
        }
    }

    fun replay() {
        val mp = mediaPlayer ?: return
        runCatching {
            mp.seekTo(0)
            _state.update { it.copy(currentPositionMs = 0L) }
            play()
        }
    }

    fun stop() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) mp.pause()
            mp.seekTo(0)
            progressJob?.cancel()
            _state.update { it.copy(isPlaying = false, currentPositionMs = 0L) }
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
        runCatching {
            mp.seekTo(clamped.toInt())
            _state.update { it.copy(currentPositionMs = clamped) }
        }
    }

    fun cyclePlaybackSpeed() {
        val next = when (_state.value.playbackSpeed) {
            1.0f -> 1.15f
            1.15f -> 1.25f
            1.25f -> 0.85f
            else -> 1.0f
        }
        _state.update { it.copy(playbackSpeed = next) }
        applyPlaybackSpeedInternal(next)
    }

    private fun applyPlaybackSpeedInternal(speed: Float) {
        val mp = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params = PlaybackParams().apply { this.speed = speed }
                mp.playbackParams = params
                if (!_state.value.isPlaying && mp.isPlaying) {
                    mp.pause()
                }
            }
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer ?: break
                val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                if (!playing) break
                val pos = runCatching { mp.currentPosition.toLong() }.getOrDefault(0L)
                _state.update { it.copy(currentPositionMs = pos) }
                delay(60L)
            }
        }
    }

    private fun releasePlayerOnly() {
        progressJob?.cancel()
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    fun release() {
        releasePlayerOnly()
        _state.value = PlayerUiState()
    }
}
