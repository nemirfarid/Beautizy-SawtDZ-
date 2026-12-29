package com.example

import android.app.Application
import com.example.data.audio.StudioAudioPlayer
import com.example.data.audio.SystemPreviewSynthesizer
import com.example.data.local.BeautizyDatabase
import com.example.data.local.EnginePreferencesStore
import com.example.data.remote.TtsBackendClient
import com.example.data.repository.StudioRepository

class AppContainer(app: Application) {
    private val database by lazy { BeautizyDatabase.getInstance(app) }
    private val prefsStore by lazy { EnginePreferencesStore(app) }
    private val backendClient by lazy { TtsBackendClient() }
    private val systemSynthesizer by lazy { SystemPreviewSynthesizer(app) }

    val repository: StudioRepository by lazy {
        StudioRepository(
            context = app,
            historyDao = database.audioHistoryDao(),
            voiceDao = database.authorizedVoiceDao(),
            prefsStore = prefsStore,
            backendClient = backendClient,
            systemSynthesizer = systemSynthesizer
        )
    }

    val audioPlayer: StudioAudioPlayer by lazy {
        StudioAudioPlayer()
    }
}

class BeautizySawtApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
