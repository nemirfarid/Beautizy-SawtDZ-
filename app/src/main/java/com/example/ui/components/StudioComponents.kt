package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.audio.PlayerUiState
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.VoiceStyle
import com.example.ui.theme.CoalCard
import com.example.ui.theme.CoalCardHigh
import com.example.ui.theme.CoalNoir
import com.example.ui.theme.CoalOutline
import com.example.ui.theme.CreamIvory
import com.example.ui.theme.CreamMuted
import com.example.ui.theme.CreamSubtle
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StatusConnected
import com.example.ui.theme.StatusConnectedBg
import com.example.ui.theme.StatusDemo
import com.example.ui.theme.StatusDemoBg
import com.example.ui.theme.StyleChaleureuseAccent
import com.example.ui.theme.StyleDynamiqueAccent
import com.example.ui.theme.StyleEleganteAccent
import com.example.ui.theme.StyleHommeAccent
import kotlin.math.max

@Composable
fun BeautizyTopBar(
    connectionStatus: ConnectionStatus,
    onStatusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConnected = connectionStatus is ConnectionStatus.Connected
    val pillBg by animateColorAsState(
        targetValue = if (isConnected) StatusConnectedBg else StatusDemoBg,
        animationSpec = tween(220),
        label = "statusPillBg"
    )
    val pillContent by animateColorAsState(
        targetValue = if (isConnected) StatusConnected else StatusDemo,
        animationSpec = tween(220),
        label = "statusPillFg"
    )
    val pillText = when (connectionStatus) {
        is ConnectionStatus.Connected -> "CONNECTÉ"
        ConnectionStatus.Checking -> "TEST…"
        else -> "MODE DÉMO"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "BEAUTIZY SAWT AI",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = CreamIvory,
                    letterSpacing = 1.6.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "DZ PREMIUM VOICE STUDIO",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = GoldPrimary,
                    letterSpacing = 1.4.sp
                ),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Surface(
            onClick = onStatusClick,
            shape = RoundedCornerShape(50),
            color = pillBg,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .border(1.dp, pillContent.copy(alpha = 0.45f), RoundedCornerShape(50))
                .testTag("engine_status_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Rounded.Wifi else Icons.Rounded.WarningAmber,
                    contentDescription = if (isConnected) "Moteur connecté" else "Mode démonstration",
                    tint = pillContent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = pillText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = pillContent,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun StudioSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(listOf(GoldChampagne, GoldAntique))
                    )
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = CreamIvory,
                        letterSpacing = 0.3.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun VoiceStyleEmblem(
    style: VoiceStyle,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = voiceStyleAccent(style)
    val bars = when (style) {
        VoiceStyle.ELEGANTE -> listOf(0.30f, 0.65f, 0.92f, 0.55f, 0.32f)
        VoiceStyle.CHALEUREUSE -> listOf(0.45f, 0.72f, 0.78f, 0.68f, 0.42f)
        VoiceStyle.DYNAMIQUE -> listOf(0.60f, 0.98f, 0.45f, 0.95f, 0.65f)
        VoiceStyle.HOMME_PRO -> listOf(0.28f, 0.58f, 0.75f, 0.62f, 0.25f)
    }

    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.22f) else CoalCardHigh)
            .border(
                width = 1.dp,
                color = if (selected) accent else CoalOutline,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val count = bars.size
            val barWidth = size.width / (count * 2f - 1f)
            bars.forEachIndexed { idx, ratio ->
                val h = size.height * ratio
                val x = idx * barWidth * 2f
                val y = (size.height - h) / 2f
                drawRoundRect(
                    color = if (selected) accent else CreamMuted.copy(alpha = 0.65f),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(barWidth, barWidth)
                )
            }
        }
    }
}

fun voiceStyleAccent(style: VoiceStyle): Color = when (style) {
    VoiceStyle.ELEGANTE -> StyleEleganteAccent
    VoiceStyle.CHALEUREUSE -> StyleChaleureuseAccent
    VoiceStyle.DYNAMIQUE -> StyleDynamiqueAccent
    VoiceStyle.HOMME_PRO -> StyleHommeAccent
}

@Composable
fun WaveformVisualizer(
    peaks: List<Float>,
    progressFraction: Float,
    accentColor: Color,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val safePeaks = if (peaks.isEmpty()) List(48) { 0.16f } else peaks
    val clampedProgress = progressFraction.coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
    ) {
        val count = safePeaks.size
        val gap = 3.dp.toPx()
        val totalGaps = gap * (count - 1).coerceAtLeast(1)
        val barWidth = max(2.dp.toPx(), (size.width - totalGaps) / count)
        val centerY = size.height / 2f

        safePeaks.forEachIndexed { idx, amp ->
            val x = idx * (barWidth + gap)
            val fraction = idx.toFloat() / (count - 1).coerceAtLeast(1).toFloat()
            val barH = max(5.dp.toPx(), size.height * amp.coerceIn(0.08f, 1f) * 0.92f)
            val color = if (fraction <= clampedProgress) {
                accentColor
            } else {
                CreamSubtle.copy(alpha = 0.28f)
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, centerY - barH / 2f),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }

        // Playhead line
        val headX = size.width * clampedProgress
        drawLine(
            color = CreamIvory,
            start = Offset(headX, 2.dp.toPx()),
            end = Offset(headX, size.height - 2.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AudioDeckCard(
    playerState: PlayerUiState,
    onTogglePlayPause: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onExportWav: () -> Unit,
    onShareWav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasAudio = !playerState.activeFilePath.isNullOrBlank()
    val accent = if (playerState.isSystemPreview) StatusDemo else GoldPrimary
    val progress = if (playerState.durationMs > 0L) {
        (playerState.currentPositionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (hasAudio) accent.copy(alpha = 0.45f) else CoalOutline,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        color = CoalCard
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GraphicEq,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (hasAudio) playerState.activeTitle else "Lecteur audio studio",
                        style = MaterialTheme.typography.titleSmall.copy(color = CreamIvory),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasAudio) {
                    Surface(
                        color = if (playerState.isSystemPreview) StatusDemoBg else GoldContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (playerState.isSystemPreview) "APERÇU SYSTÈME" else "WAV DARIDJA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = accent,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (hasAudio) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${playerState.activeEngineName} · ${playerState.sampleRate / 1000.0} kHz",
                    style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                WaveformVisualizer(
                    peaks = playerState.waveformPeaks,
                    progressFraction = progress,
                    accentColor = accent,
                    onSeekFraction = { frac ->
                        onSeekTo((playerState.durationMs * frac).toLong())
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDuration(playerState.currentPositionMs),
                        style = MaterialTheme.typography.labelMedium.copy(color = CreamIvory)
                    )
                    Text(
                        text = formatDuration(playerState.durationMs),
                        style = MaterialTheme.typography.labelMedium.copy(color = CreamSubtle)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onReplay,
                            modifier = Modifier.testTag("player_replay_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Replay,
                                contentDescription = stringResource(R.string.cd_replay_audio),
                                tint = CreamMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Surface(
                            onClick = onTogglePlayPause,
                            shape = CircleShape,
                            color = accent,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("player_play_pause_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playerState.isPlaying) {
                                        stringResource(R.string.cd_pause_audio)
                                    } else {
                                        stringResource(R.string.cd_play_audio)
                                    },
                                    tint = CoalNoir,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onStop,
                            modifier = Modifier.testTag("player_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Stop,
                                contentDescription = stringResource(R.string.cd_stop_audio),
                                tint = CreamMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = onCycleSpeed,
                            shape = RoundedCornerShape(8.dp),
                            color = CoalCardHigh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(1.dp, CoalOutline, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = "${String.format(java.util.Locale.US, "%.2f", playerState.playbackSpeed)}×",
                                style = MaterialTheme.typography.labelMedium.copy(color = GoldChampagne),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        IconButton(
                            onClick = onShareWav,
                            modifier = Modifier.testTag("player_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.cd_share_audio),
                                tint = CreamIvory,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onExportWav,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("download_wav_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = stringResource(R.string.cd_export_wav),
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_download_wav),
                        color = GoldPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Aucun fichier chargé. Générez une voix depuis un backend daridja connecté ou ouvrez un enregistrement depuis l'historique.",
                    style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                )
            }

            if (!playerState.error.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = playerState.error,
                    style = MaterialTheme.typography.bodySmall.copy(color = StatusDemo)
                )
            }
        }
    }
}

fun formatDuration(durationMs: Long): String {
    val totalSec = (durationMs.coerceAtLeast(0L)) / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(java.util.Locale.US, "%02d:%02d", min, sec)
}
