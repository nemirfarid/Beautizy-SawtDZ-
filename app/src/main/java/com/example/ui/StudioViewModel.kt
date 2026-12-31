package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.audio.PlayerUiState
import com.example.data.audio.StudioAudioPlayer
import com.example.data.local.AudioHistoryEntity
import com.example.data.local.AuthorizedVoiceEntity
import com.example.data.repository.StudioRepository
import com.example.domain.daridja.DaridjaNormalizer
import com.example.domain.daridja.ScriptGenerator
import com.example.domain.license.ModelCatalog
import com.example.domain.model.BackendAdapter
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.EngineConfig
import com.example.domain.model.EngineModelSpec
import com.example.domain.model.HistoryFilter
import com.example.domain.model.NormalizationChange
import com.example.domain.model.PauseMode
import com.example.domain.model.ScriptCategory
import com.example.domain.model.ScriptLanguageMix
import com.example.domain.model.StudioDestination
import com.example.domain.model.VoiceStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudioUiState(
    val currentTab: StudioDestination = StudioDestination.STUDIO,
    val scriptText: String = "سلام حبيبتي، rani جبتلك Sérum Éclat Or من BEAUTIZY! هايل بزاف w 58 wilaya livraison dispo. 2500 DA فقط.",
    val previousScriptBeforeNormalize: String? = null,
    val normalizationChanges: List<NormalizationChange> = emptyList(),
    val selectedStyle: VoiceStyle = VoiceStyle.ELEGANTE,
    val speed: Float = VoiceStyle.ELEGANTE.defaultSpeed,
    val pauseMode: PauseMode = VoiceStyle.ELEGANTE.defaultPauseMode,
    val expressiveness: Float = VoiceStyle.ELEGANTE.defaultExpressiveness,
    val connectionStatus: ConnectionStatus = ConnectionStatus.Disconnected,
    val isGenerating: Boolean = false,
    val generatingLabel: String = "",
    val showDemoModeDialog: Boolean = false,
    val showScriptGeneratorSheet: Boolean = false,
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val historySearchQuery: String = "",
    val scriptVariationCounter: Int = 0,
    val pendingExportSourcePath: String? = null,
    val pendingExportSuggestedName: String = "beautizy_sawt.wav"
) {
    val estimatedDurationSec: Double
        get() = DaridjaNormalizer.estimateDurationSeconds(scriptText, speed, pauseMode)
}

sealed interface StudioEvent {
    data class ShowMessage(val text: String) : StudioEvent
    data class LaunchWavExport(val suggestedFileName: String) : StudioEvent
    data class LaunchShareIntent(val intent: Intent) : StudioEvent
}

class StudioViewModel(
    private val repository: StudioRepository,
    val audioPlayer: StudioAudioPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<StudioEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<StudioEvent> = _events.asSharedFlow()

    val historyItems: StateFlow<List<AudioHistoryEntity>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val authorizedVoices: StateFlow<List<AuthorizedVoiceEntity>> = repository.authorizedVoicesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val engineConfig: StateFlow<EngineConfig> = repository.engineConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EngineConfig())

    val playerState: StateFlow<PlayerUiState> = audioPlayer.state

    val activeModelSpec: EngineModelSpec
        get() = ModelCatalog.findById(engineConfig.value.selectedModelId)

    fun navigateTo(destination: StudioDestination) {
        _uiState.update { it.copy(currentTab = destination) }
    }

    fun updateScriptText(newText: String) {
        _uiState.update { it.copy(scriptText = newText) }
    }

    fun appendExpression(expr: String) {
        _uiState.update { state ->
            val sep = if (state.scriptText.isBlank() || state.scriptText.endsWith(" ") || state.scriptText.endsWith("\n")) "" else " "
            state.copy(scriptText = state.scriptText + sep + expr)
        }
    }

    fun clearScript() {
        _uiState.update {
            it.copy(
                previousScriptBeforeNormalize = it.scriptText.takeIf { s -> s.isNotBlank() },
                scriptText = "",
                normalizationChanges = emptyList()
            )
        }
    }

    fun normalizeDaridja() {
        val current = _uiState.value
        val result = DaridjaNormalizer.normalize(
            input = current.scriptText,
            pauseMode = current.pauseMode
        )
        if (result.normalizedText == current.scriptText && result.changes.isEmpty()) {
            _events.tryEmit(StudioEvent.ShowMessage("Le script est déjà bien normalisé."))
            return
        }
        _uiState.update {
            it.copy(
                previousScriptBeforeNormalize = current.scriptText,
                scriptText = result.normalizedText,
                normalizationChanges = result.changes
            )
        }
        val count = result.changes.size
        _events.tryEmit(
            StudioEvent.ShowMessage(
                if (count > 0) "$count correction(s) daridja appliquée(s)."
                else "Texte nettoyé et ponctuation équilibrée."
            )
        )
    }

    fun undoNormalization() {
        val prev = _uiState.value.previousScriptBeforeNormalize ?: return
        _uiState.update {
            it.copy(
                scriptText = prev,
                previousScriptBeforeNormalize = null,
                normalizationChanges = emptyList()
            )
        }
    }

    fun selectVoiceStyle(style: VoiceStyle) {
        _uiState.update {
            it.copy(
                selectedStyle = style,
                speed = style.defaultSpeed,
                pauseMode = style.defaultPauseMode,
                expressiveness = style.defaultExpressiveness
            )
        }
    }

    fun updateSpeed(value: Float) {
        _uiState.update { it.copy(speed = value.coerceIn(0.75f, 1.35f)) }
    }

    fun updatePauseMode(mode: PauseMode) {
        _uiState.update { it.copy(pauseMode = mode) }
    }

    fun updateExpressiveness(value: Float) {
        _uiState.update { it.copy(expressiveness = value.coerceIn(0f, 1f)) }
    }

    fun setScriptGeneratorVisible(visible: Boolean) {
        _uiState.update { it.copy(showScriptGeneratorSheet = visible) }
    }

    fun generateAdScript(
        category: ScriptCategory,
        style: VoiceStyle,
        languageMix: ScriptLanguageMix,
        productName: String,
        promoText: String,
        includeDelivery: Boolean
    ) {
        val nextVar = _uiState.value.scriptVariationCounter
        val generated = ScriptGenerator.generate(
            category = category,
            style = style,
            languageMix = languageMix,
            productName = productName,
            promoText = promoText,
            includeDelivery = includeDelivery,
            variationIndex = nextVar
        )
        _uiState.update {
            it.copy(
                previousScriptBeforeNormalize = it.scriptText,
                scriptText = generated,
                selectedStyle = style,
                speed = style.defaultSpeed,
                pauseMode = style.defaultPauseMode,
                expressiveness = style.defaultExpressiveness,
                normalizationChanges = emptyList(),
                showScriptGeneratorSheet = false,
                scriptVariationCounter = nextVar + 1
            )
        }
        _events.tryEmit(StudioEvent.ShowMessage("Script publicitaire BEAUTIZY inséré dans l'éditeur."))
    }

    fun dismissDemoModeDialog() {
        _uiState.update { it.copy(showDemoModeDialog = false) }
    }

    fun onGenerateVoiceClicked() {
        val text = _uiState.value.scriptText.trim()
        if (text.isEmpty()) {
            _events.tryEmit(StudioEvent.ShowMessage("Saisissez d'abord un script publicitaire."))
            return
        }

        val config = engineConfig.value
        val isLocalHadraReadyToRun = config.selectedModelId == "hadra_tts_piper" &&
            config.endpointUrl.isBlank()
        val isBackendConfigured = isLocalHadraReadyToRun ||
            (config.endpointUrl.isNotBlank() &&
                _uiState.value.connectionStatus is ConnectionStatus.Connected)

        if (!isBackendConfigured) {
            // Honest rule: never fake a Daridja neural voice. Show explicit Demo Mode dialog!
            _uiState.update { it.copy(showDemoModeDialog = true) }
            return
        }

        val state = _uiState.value
        val normalized = DaridjaNormalizer.normalize(text, state.pauseMode).normalizedText
        val activeVoice = authorizedVoices.value.firstOrNull { it.isActive }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    generatingLabel = "Synthèse daridja via ${activeModelSpec.displayName}…"
                )
            }
            val result = repository.synthesizeWithBackend(
                config = config,
                originalScript = text,
                normalizedScript = normalized,
                style = state.selectedStyle,
                speed = state.speed,
                pauseMode = state.pauseMode,
                expressiveness = state.expressiveness,
                activeVoice = activeVoice
            )
            _uiState.update { it.copy(isGenerating = false, generatingLabel = "") }

            result.onSuccess { entity ->
                loadHistoryAudio(entity, autoPlay = true)
                _events.tryEmit(StudioEvent.ShowMessage("Voix générée et ajoutée à l'historique."))
            }.onFailure { err ->
                _events.tryEmit(StudioEvent.ShowMessage(err.message ?: "Échec de génération audio."))
            }
        }
    }

    fun generateSystemPreviewWav() {
        val state = _uiState.value
        val text = state.scriptText.trim()
        if (text.isEmpty()) return

        _uiState.update {
            it.copy(
                showDemoModeDialog = false,
                isGenerating = true,
                generatingLabel = "Export WAV d'aperçu système (non-Daridja)…"
            )
        }

        val activeVoice = authorizedVoices.value.firstOrNull { it.isActive }
        viewModelScope.launch {
            val res = repository.synthesizeSystemPreview(
                originalScript = text,
                normalizedScript = text,
                style = state.selectedStyle,
                speed = state.speed,
                pauseMode = state.pauseMode,
                expressiveness = state.expressiveness,
                activeVoice = activeVoice
            )
            _uiState.update { it.copy(isGenerating = false, generatingLabel = "") }

            res.onSuccess { entity ->
                loadHistoryAudio(entity, autoPlay = true)
                _events.tryEmit(
                    StudioEvent.ShowMessage("Aperçu système créé (non-Daridja). Testez le lecteur ou l'export WAV.")
                )
            }.onFailure { err ->
                _events.tryEmit(StudioEvent.ShowMessage(err.message ?: "Aperçu système indisponible."))
            }
        }
    }

    fun saveCurrentScriptToHistory() {
        val state = _uiState.value
        val text = state.scriptText.trim()
        if (text.isEmpty()) {
            _events.tryEmit(StudioEvent.ShowMessage("Aucun script à sauvegarder."))
            return
        }
        viewModelScope.launch {
            repository.saveScriptOnly(
                originalScript = text,
                normalizedScript = text,
                style = state.selectedStyle,
                speed = state.speed,
                pauseMode = state.pauseMode,
                expressiveness = state.expressiveness
            )
            _events.tryEmit(StudioEvent.ShowMessage("Script sauvegardé dans l'historique local."))
        }
    }

    fun loadHistoryAudio(item: AudioHistoryEntity, autoPlay: Boolean = true) {
        val path = item.audioFilePath ?: return
        viewModelScope.launch {
            val peaks = repository.inspectWavPeaks(path)
            audioPlayer.loadAndPlay(
                audioId = item.id,
                filePath = path,
                title = item.title,
                engineName = item.engineName,
                isSystemPreview = item.isSystemPreview,
                sampleRate = item.sampleRate.takeIf { it > 0 } ?: 22050,
                fallbackDurationMs = item.durationMs,
                waveformPeaks = peaks,
                autoPlay = autoPlay
            )
        }
    }

    fun loadScriptIntoEditor(item: AudioHistoryEntity) {
        val style = VoiceStyle.fromId(item.voiceStyleId)
        val pause = PauseMode.entries.find { it.id == item.pauseModeId } ?: PauseMode.MOYENNES
        _uiState.update {
            it.copy(
                scriptText = item.normalizedScript.ifBlank { item.originalScript },
                selectedStyle = style,
                speed = item.speed,
                pauseMode = pause,
                expressiveness = item.expressiveness,
                normalizationChanges = emptyList(),
                currentTab = StudioDestination.STUDIO
            )
        }
        _events.tryEmit(StudioEvent.ShowMessage("Script rechargé dans l'éditeur Studio."))
    }

    fun deleteHistoryItem(item: AudioHistoryEntity) {
        if (playerState.value.activeAudioId == item.id) {
            audioPlayer.stop()
        }
        viewModelScope.launch {
            repository.deleteHistoryItem(item)
            _events.tryEmit(StudioEvent.ShowMessage("Élément supprimé."))
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        _uiState.update { it.copy(historyFilter = filter) }
    }

    fun updateHistorySearch(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun requestWavExport(sourcePath: String?, title: String) {
        if (sourcePath.isNullOrBlank()) {
            _events.tryEmit(StudioEvent.ShowMessage("Aucun fichier WAV prêt à exporter."))
            return
        }
        val safeName = title
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(28)
            .ifBlank { "beautizy_spot" }
        val fileName = "${safeName}.wav"
        _uiState.update {
            it.copy(
                pendingExportSourcePath = sourcePath,
                pendingExportSuggestedName = fileName
            )
        }
        _events.tryEmit(StudioEvent.LaunchWavExport(fileName))
    }

    fun completeWavExport(destinationUri: Uri?) {
        val source = _uiState.value.pendingExportSourcePath
        _uiState.update { it.copy(pendingExportSourcePath = null) }
        if (destinationUri == null || source.isNullOrBlank()) return

        viewModelScope.launch {
            val res = repository.exportWavToUri(source, destinationUri)
            res.onSuccess {
                _events.tryEmit(StudioEvent.ShowMessage("Fichier WAV exporté avec succès."))
            }.onFailure { err ->
                _events.tryEmit(StudioEvent.ShowMessage(err.message ?: "Erreur d'export WAV."))
            }
        }
    }

    fun shareAudioWav(sourcePath: String?, title: String) {
        if (sourcePath.isNullOrBlank()) return
        val intent = runCatching { repository.buildShareWavIntent(sourcePath, title) }.getOrNull()
        if (intent != null) {
            _events.tryEmit(StudioEvent.LaunchShareIntent(intent))
        } else {
            _events.tryEmit(StudioEvent.ShowMessage("Impossible de partager ce fichier WAV."))
        }
    }

    fun addAuthorizedVoice(
        name: String,
        style: VoiceStyle,
        speakerId: String,
        referenceUri: String?,
        referenceLabel: String?,
        consentNote: String
    ) {
        viewModelScope.launch {
            repository.addAuthorizedVoice(
                name = name,
                style = style,
                backendSpeakerId = speakerId,
                referenceAudioUri = referenceUri,
                referenceAudioLabel = referenceLabel,
                consentNote = consentNote,
                setAsActive = true
            )
            _uiState.update { it.copy(selectedStyle = style) }
            _events.tryEmit(StudioEvent.ShowMessage("Voix autorisée \"$name\" ajoutée et activée."))
        }
    }

    fun toggleActiveVoice(voice: AuthorizedVoiceEntity) {
        viewModelScope.launch {
            if (voice.isActive) {
                repository.setActiveVoice(null)
                _events.tryEmit(StudioEvent.ShowMessage("Profil vocal détaché du studio."))
            } else {
                repository.setActiveVoice(voice.id)
                _uiState.update { it.copy(selectedStyle = VoiceStyle.fromId(voice.voiceStyleId)) }
                _events.tryEmit(StudioEvent.ShowMessage("Voix \"${voice.name}\" prête pour la prochaine publicité."))
            }
        }
    }

    fun deleteAuthorizedVoice(voiceId: Long) {
        viewModelScope.launch {
            repository.deleteAuthorizedVoice(voiceId)
            _events.tryEmit(StudioEvent.ShowMessage("Profil vocal retiré."))
        }
    }

    fun saveAndTestBackend(
        endpointUrl: String,
        bearerToken: String,
        adapter: BackendAdapter,
        selectedModelId: String
    ) {
        viewModelScope.launch {
            repository.saveEngineConfig(endpointUrl, bearerToken, adapter, selectedModelId)
            if (endpointUrl.isBlank()) {
                _uiState.update { it.copy(connectionStatus = ConnectionStatus.Disconnected) }
                _events.tryEmit(StudioEvent.ShowMessage("Mode démonstration actif (aucun endpoint configuré)."))
                return@launch
            }
            _uiState.update { it.copy(connectionStatus = ConnectionStatus.Checking) }
            val status = repository.testConnection(
                EngineConfig(
                    endpointUrl = endpointUrl.trim().trimEnd('/'),
                    bearerToken = bearerToken.trim(),
                    adapter = adapter,
                    selectedModelId = selectedModelId
                )
            )
            _uiState.update { it.copy(connectionStatus = status) }
            when (status) {
                is ConnectionStatus.Connected ->
                    _events.tryEmit(StudioEvent.ShowMessage("Connecté à ${status.engineName} (${status.latencyMs} ms)."))
                is ConnectionStatus.Error ->
                    _events.tryEmit(StudioEvent.ShowMessage(status.message))
                else -> Unit
            }
        }
    }

    fun selectModelOnly(modelId: String) {
        val current = engineConfig.value
        viewModelScope.launch {
            repository.saveEngineConfig(
                endpointUrl = current.endpointUrl,
                bearerToken = current.bearerToken,
                adapter = current.adapter,
                selectedModelId = modelId
            )
        }
    }

    fun notifyUser(message: String) {
        _events.tryEmit(StudioEvent.ShowMessage(message))
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }

    class Factory(
        private val repository: StudioRepository,
        private val audioPlayer: StudioAudioPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioViewModel(repository, audioPlayer) as T
        }
    }
}
