package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.license.ModelCatalog
import com.example.domain.model.StudioDestination
import com.example.ui.StudioEvent
import com.example.ui.StudioViewModel
import com.example.ui.components.BeautizyTopBar
import com.example.ui.screens.EngineScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ScriptGeneratorSheet
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.VoicesScreen
import com.example.ui.theme.BeautizySawtTheme
import com.example.ui.theme.CoalElevated
import com.example.ui.theme.CoalNoir
import com.example.ui.theme.CoalOutlineSubtle
import com.example.ui.theme.CreamIvory
import com.example.ui.theme.CreamSubtle
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as BeautizySawtApp
        val factory = StudioViewModel.Factory(
            repository = app.container.repository,
            audioPlayer = app.container.audioPlayer
        )

        setContent {
            BeautizySawtTheme {
                val vm: StudioViewModel = viewModel(factory = factory)
                BeautizySawtRoot(viewModel = vm)
            }
        }
    }
}

private data class NavItemSpec(
    val destination: StudioDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(StudioDestination.STUDIO, Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
    NavItemSpec(StudioDestination.VOICES, Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    NavItemSpec(StudioDestination.HISTORY, Icons.Filled.History, Icons.Outlined.History),
    NavItemSpec(StudioDestination.ENGINE, Icons.Filled.Tune, Icons.Outlined.Tune)
)

@Composable
private fun BeautizySawtRoot(viewModel: StudioViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val history by viewModel.historyItems.collectAsStateWithLifecycle()
    val voices by viewModel.authorizedVoices.collectAsStateWithLifecycle()
    val engineConfig by viewModel.engineConfig.collectAsStateWithLifecycle()

    val activeModel = remember(engineConfig.selectedModelId) {
        ModelCatalog.findById(engineConfig.selectedModelId)
    }
    val activeVoice = remember(voices) { voices.firstOrNull { it.isActive } }

    // Zero-permission SAF WAV export
    val wavExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/wav")
    ) { uri ->
        viewModel.completeWavExport(uri)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is StudioEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is StudioEvent.LaunchWavExport -> wavExportLauncher.launch(event.suggestedFileName)
                is StudioEvent.LaunchShareIntent -> {
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(event.intent, "Partager la voix WAV BEAUTIZY")
                        )
                    }
                }
            }
        }
    }

    // Back gesture returns secondary tabs to Studio
    BackHandler(enabled = uiState.currentTab != StudioDestination.STUDIO) {
        viewModel.navigateTo(StudioDestination.STUDIO)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CoalNoir)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = CoalNoir,
            contentColor = CreamIvory,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = CoalOutlineSubtle, thickness = 1.dp)
                        NavigationBar(
                            containerColor = CoalElevated,
                            contentColor = CreamIvory,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.currentTab == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.destination.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.destination.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GoldPrimary,
                                        selectedTextColor = GoldPrimary,
                                        indicatorColor = GoldContainer,
                                        unselectedIconColor = CreamSubtle,
                                        unselectedTextColor = CreamSubtle
                                    ),
                                    modifier = Modifier.testTag("nav_${item.destination.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CoalElevated,
                        contentColor = CreamIvory,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.currentTab == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.destination.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GoldPrimary,
                                    selectedTextColor = GoldPrimary,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = CreamSubtle,
                                    unselectedTextColor = CreamSubtle
                                ),
                                modifier = Modifier.testTag("rail_${item.destination.route}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    BeautizyTopBar(
                        connectionStatus = uiState.connectionStatus,
                        onStatusClick = { viewModel.navigateTo(StudioDestination.ENGINE) }
                    )

                    Crossfade(
                        targetState = uiState.currentTab,
                        label = "studioTabCrossfade",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (tab) {
                                StudioDestination.STUDIO -> StudioScreen(
                                    uiState = uiState,
                                    playerState = playerState,
                                    activeModel = activeModel,
                                    activeAuthorizedVoice = activeVoice,
                                    onScriptChange = viewModel::updateScriptText,
                                    onAppendExpression = viewModel::appendExpression,
                                    onClearScript = viewModel::clearScript,
                                    onNormalizeDaridja = viewModel::normalizeDaridja,
                                    onUndoNormalize = viewModel::undoNormalization,
                                    onOpenScriptGenerator = { viewModel.setScriptGeneratorVisible(true) },
                                    onSelectStyle = viewModel::selectVoiceStyle,
                                    onSpeedChange = viewModel::updateSpeed,
                                    onPauseModeChange = viewModel::updatePauseMode,
                                    onExpressivenessChange = viewModel::updateExpressiveness,
                                    onGenerateVoice = viewModel::onGenerateVoiceClicked,
                                    onSaveScript = viewModel::saveCurrentScriptToHistory,
                                    onOpenEngineSettings = { viewModel.navigateTo(StudioDestination.ENGINE) },
                                    onOpenVoicesVault = { viewModel.navigateTo(StudioDestination.VOICES) },
                                    onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
                                    onReplay = viewModel.audioPlayer::replay,
                                    onStop = viewModel.audioPlayer::stop,
                                    onSeekTo = viewModel.audioPlayer::seekTo,
                                    onCycleSpeed = viewModel.audioPlayer::cyclePlaybackSpeed,
                                    onExportWav = {
                                        viewModel.requestWavExport(
                                            playerState.activeFilePath,
                                            playerState.activeTitle
                                        )
                                    },
                                    onShareWav = {
                                        viewModel.shareAudioWav(
                                            playerState.activeFilePath,
                                            playerState.activeTitle
                                        )
                                    },
                                    onDismissDemoDialog = viewModel::dismissDemoModeDialog,
                                    onTriggerSystemPreview = viewModel::generateSystemPreviewWav
                                )

                                StudioDestination.VOICES -> VoicesScreen(
                                    voices = voices,
                                    onAddVoice = viewModel::addAuthorizedVoice,
                                    onToggleActive = viewModel::toggleActiveVoice,
                                    onDeleteVoice = viewModel::deleteAuthorizedVoice
                                )

                                StudioDestination.HISTORY -> HistoryScreen(
                                    items = history,
                                    filter = uiState.historyFilter,
                                    searchQuery = uiState.historySearchQuery,
                                    activePlayingId = playerState.activeAudioId,
                                    onFilterChange = viewModel::setHistoryFilter,
                                    onSearchChange = viewModel::updateHistorySearch,
                                    onPlay = { item ->
                                        viewModel.loadHistoryAudio(item, autoPlay = true)
                                        viewModel.navigateTo(StudioDestination.STUDIO)
                                    },
                                    onLoadToEditor = viewModel::loadScriptIntoEditor,
                                    onExportWav = { item ->
                                        viewModel.requestWavExport(item.audioFilePath, item.title)
                                    },
                                    onDelete = viewModel::deleteHistoryItem,
                                    onGoToStudio = { viewModel.navigateTo(StudioDestination.STUDIO) }
                                )

                                StudioDestination.ENGINE -> EngineScreen(
                                    config = engineConfig,
                                    connectionStatus = uiState.connectionStatus,
                                    onSaveAndTest = viewModel::saveAndTestBackend,
                                    onSelectModel = viewModel::selectModelOnly,
                                    onNotify = viewModel::notifyUser
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showScriptGeneratorSheet) {
        ScriptGeneratorSheet(
            initialStyle = uiState.selectedStyle,
            onDismiss = { viewModel.setScriptGeneratorVisible(false) },
            onGenerate = viewModel::generateAdScript
        )
    }
}
