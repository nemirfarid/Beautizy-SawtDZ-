package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.audio.PlayerUiState
import com.example.data.local.AuthorizedVoiceEntity
import com.example.domain.daridja.DaridjaNormalizer
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.EngineModelSpec
import com.example.domain.model.PauseMode
import com.example.domain.model.VoiceStyle
import com.example.ui.StudioUiState
import com.example.ui.components.AudioDeckCard
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.VoiceStyleEmblem
import com.example.ui.components.voiceStyleAccent
import com.example.ui.theme.CoalCard
import com.example.ui.theme.CoalCardHigh
import com.example.ui.theme.CoalNoir
import com.example.ui.theme.CoalOutline
import com.example.ui.theme.CreamIvory
import com.example.ui.theme.CreamMuted
import com.example.ui.theme.CreamSubtle
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StatusConnected
import com.example.ui.theme.StatusDemo
import com.example.ui.theme.StatusDemoBg
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    uiState: StudioUiState,
    playerState: PlayerUiState,
    activeModel: EngineModelSpec,
    activeAuthorizedVoice: AuthorizedVoiceEntity?,
    onScriptChange: (String) -> Unit,
    onAppendExpression: (String) -> Unit,
    onClearScript: () -> Unit,
    onNormalizeDaridja: () -> Unit,
    onUndoNormalize: () -> Unit,
    onOpenScriptGenerator: () -> Unit,
    onSelectStyle: (VoiceStyle) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPauseModeChange: (PauseMode) -> Unit,
    onExpressivenessChange: (Float) -> Unit,
    onGenerateVoice: () -> Unit,
    onSaveScript: () -> Unit,
    onOpenEngineSettings: () -> Unit,
    onOpenVoicesVault: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onExportWav: () -> Unit,
    onShareWav: () -> Unit,
    onDismissDemoDialog: () -> Unit,
    onTriggerSystemPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConnected = uiState.connectionStatus is ConnectionStatus.Connected
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero)
    } else null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Luxury Studio Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, CoalOutline, RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_studio_hero,
                    contentDescription = stringResource(R.string.cd_studio_hero),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.35f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    CoalNoir.copy(alpha = 0.90f),
                                    CoalNoir.copy(alpha = 0.58f),
                                    CoalNoir.copy(alpha = 0.28f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                        .fillMaxWidth(0.78f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isConnected) "MOTEUR ACTIF · ${activeModel.displayName}" else "STUDIO HORS-LIGNE · PRÊT À CONNECTER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isConnected) StatusConnected else GoldChampagne,
                            letterSpacing = 1.1.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Voix publicitaires en daridja algérienne",
                        style = MaterialTheme.typography.headlineSmall.copy(color = CreamIvory),
                        maxLines = 2
                    )
                    Text(
                        text = "Écriture, normalisation FR-DZ et export WAV professionnel.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted),
                        maxLines = 2
                    )
                }
            }

            // Explicit Demo Mode Transparency Banner when backend is disconnected
            AnimatedVisibility(visible = !isConnected) {
                Surface(
                    onClick = onOpenEngineSettings,
                    color = StatusDemoBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, StatusDemo.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .testTag("demo_mode_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = StatusDemo,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mode démonstration actif — aucun moteur daridja connecté",
                                style = MaterialTheme.typography.labelLarge.copy(color = StatusDemo)
                            )
                            Text(
                                text = "Aucune voix IA n'est simulée. Touchez pour connecter KasbahTTS, Hadra-TTS-piper ou votre serveur local.",
                                style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted)
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Configurer le moteur",
                            tint = StatusDemo,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Authorized Voice Reuse Strip
            if (activeAuthorizedVoice != null) {
                Surface(
                    onClick = onOpenVoicesVault,
                    color = GoldContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Identité vocale active : ${activeAuthorizedVoice.name}",
                                style = MaterialTheme.typography.labelLarge.copy(color = GoldChampagne),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Autorisation confirmée · réutilisée sur cette campagne",
                                style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 1. Script Editor Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Éditeur de script publicitaire",
                    subtitle = "Daridja, français ou mélange naturel FR-DZ",
                    trailing = {
                        Text(
                            text = "≈ ${String.format(Locale.US, "%.1f", uiState.estimatedDurationSec)} s",
                            style = MaterialTheme.typography.labelMedium.copy(color = GoldPrimary)
                        )
                    }
                )

                Surface(
                    color = CoalCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CoalOutline, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        OutlinedTextField(
                            value = uiState.scriptText,
                            onValueChange = onScriptChange,
                            placeholder = {
                                Text("Écrivez votre spot BEAUTIZY ici (ex : سلام حبيبتي، rani جبتلك…)")
                            },
                            minLines = 4,
                            maxLines = 8,
                            colors = beautizyFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("script_editor_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Daridja Expression Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DaridjaNormalizer.quickExpressions.forEach { (expr, _) ->
                                Surface(
                                    onClick = { onAppendExpression(expr) },
                                    color = CoalCardHigh,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .border(1.dp, CoalOutline, RoundedCornerShape(50))
                                ) {
                                    Text(
                                        text = "+ $expr",
                                        style = MaterialTheme.typography.bodySmall.copy(color = CreamIvory),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onNormalizeDaridja,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("normalize_daridja_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoFixHigh,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Normaliser",
                                    color = GoldPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenScriptGenerator,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_script_generator_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = CreamIvory,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Idée script",
                                    color = CreamIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            IconButton(
                                onClick = onClearScript,
                                modifier = Modifier.testTag("clear_script_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Effacer le script",
                                    tint = CreamSubtle,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Normalization Diff Card with Undo
                        AnimatedVisibility(visible = uiState.normalizationChanges.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CoalCardHigh)
                                    .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${uiState.normalizationChanges.size} amélioration(s) daridja",
                                        style = MaterialTheme.typography.labelLarge.copy(color = GoldChampagne)
                                    )
                                    TextButton(
                                        onClick = onUndoNormalize,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Undo,
                                            contentDescription = null,
                                            tint = CreamMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Annuler", color = CreamMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                uiState.normalizationChanges.take(5).forEach { change ->
                                    Text(
                                        text = "• \"${change.original}\" → \"${change.normalized}\" (${change.reason})",
                                        style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Voice Style Selection (2x2 Grid)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Style vocal",
                    subtitle = "Choisissez la signature émotionnelle BEAUTIZY",
                    trailing = {
                        TextButton(onClick = onOpenVoicesVault) {
                            Text("Mes voix", color = GoldPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                )

                val styles = VoiceStyle.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (rowIndex in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (colIndex in 0 until 2) {
                                val style = styles[rowIndex * 2 + colIndex]
                                VoiceStyleCard(
                                    style = style,
                                    selected = uiState.selectedStyle == style,
                                    onClick = { onSelectStyle(style) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Acoustic Controls (transparently mapped to active engine capabilities)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Réglages d'interprétation",
                    subtitle = "Paramètres adaptés au moteur ${activeModel.displayName}"
                )

                Surface(
                    color = CoalCard,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CoalOutline, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Speed
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Débit vocal",
                                    style = MaterialTheme.typography.titleSmall.copy(color = CreamIvory)
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", uiState.speed)}×",
                                    style = MaterialTheme.typography.labelMedium.copy(color = GoldPrimary)
                                )
                            }
                            Slider(
                                value = uiState.speed,
                                onValueChange = onSpeedChange,
                                valueRange = 0.75f..1.35f,
                                enabled = activeModel.supportsSpeed,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldPrimary,
                                    activeTrackColor = GoldPrimary,
                                    inactiveTrackColor = CoalCardHigh
                                )
                            )
                        }

                        // Pause mode
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pauses & respirations",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (activeModel.supportsPauses) CreamIvory else CreamSubtle
                                    )
                                )
                                if (!activeModel.supportsPauses) {
                                    Text(
                                        text = "Non supporté par ${activeModel.displayName}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = StatusDemo)
                                    )
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PauseMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = uiState.pauseMode == mode,
                                        enabled = activeModel.supportsPauses,
                                        onClick = { onPauseModeChange(mode) },
                                        label = {
                                            Text(
                                                text = "${mode.label} (${mode.silenceMs} ms)",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        },
                                        colors = beautizyChipColors()
                                    )
                                }
                            }
                        }

                        // Expressiveness
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Expressivité",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = if (activeModel.supportsExpressiveness) CreamIvory else CreamSubtle
                                    )
                                )
                                Text(
                                    text = if (activeModel.supportsExpressiveness) {
                                        "${(uiState.expressiveness * 100).toInt()} %"
                                    } else {
                                        "N/A"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (activeModel.supportsExpressiveness) GoldPrimary else CreamSubtle
                                    )
                                )
                            }
                            Slider(
                                value = uiState.expressiveness,
                                onValueChange = onExpressivenessChange,
                                valueRange = 0f..1f,
                                enabled = activeModel.supportsExpressiveness,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldPrimary,
                                    activeTrackColor = GoldPrimary,
                                    inactiveTrackColor = CoalCardHigh
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = CreamSubtle,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Les curseurs sont transmis fidèlement au backend actif selon les capacités réelles du modèle.",
                                style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                            )
                        }
                    }
                }
            }

            // 4. Primary Generate CTA + Save Script
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onGenerateVoice,
                    enabled = !uiState.isGenerating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = CoalNoir,
                        disabledContainerColor = GoldPrimary.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("generate_voice_button")
                ) {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(
                            color = CoalNoir,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.generatingLabel.ifBlank { "Génération…" },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_generate_voice),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    onClick = onSaveScript,
                    color = CoalCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .size(56.dp)
                        .border(1.dp, CoalOutline, RoundedCornerShape(16.dp))
                        .testTag("save_script_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = "Sauvegarder le script",
                            tint = GoldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 5. Integrated Audio Deck Player
            AudioDeckCard(
                playerState = playerState,
                onTogglePlayPause = onTogglePlayPause,
                onReplay = onReplay,
                onStop = onStop,
                onSeekTo = onSeekTo,
                onCycleSpeed = onCycleSpeed,
                onExportWav = onExportWav,
                onShareWav = onShareWav
            )
        }
    }

    if (uiState.showDemoModeDialog) {
        AlertDialog(
            onDismissRequest = onDismissDemoDialog,
            containerColor = CoalCard,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.GraphicEq,
                    contentDescription = null,
                    tint = StatusDemo,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Mode démonstration",
                    style = MaterialTheme.typography.headlineSmall.copy(color = CreamIvory)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Aucun moteur vocal daridja (KasbahTTS, Hadra-TTS-piper ou serveur local) n'est actuellement connecté.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = CreamMuted)
                    )
                    Text(
                        text = "Conformément à notre engagement qualité, BEAUTIZY SAWT AI ne simule jamais de fausse voix IA algérienne.",
                        style = MaterialTheme.typography.bodySmall.copy(color = GoldChampagne)
                    )
                    Text(
                        text = "Vous pouvez connecter un backend open source gratuit dans l'onglet Moteur, ou créer un aperçu WAV avec la voix système Android (non-Daridja) uniquement pour vérifier le minutage et l'export.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissDemoDialog()
                        onOpenEngineSettings()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = CoalNoir
                    ),
                    modifier = Modifier.testTag("demo_dialog_configure_button")
                ) {
                    Text("Configurer un moteur")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onTriggerSystemPreview,
                    modifier = Modifier.testTag("demo_dialog_system_preview_button")
                ) {
                    Text("Aperçu système WAV", color = CreamIvory)
                }
            }
        )
    }
}

@Composable
private fun VoiceStyleCard(
    style: VoiceStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = voiceStyleAccent(style)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) CoalCardHigh else CoalCard,
        modifier = modifier
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else CoalOutline,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("voice_style_${style.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoiceStyleEmblem(style = style, selected = selected)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = style.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (selected) CreamIvory else CreamMuted,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = style.recommendedFor,
                    style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
