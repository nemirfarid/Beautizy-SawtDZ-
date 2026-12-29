package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AudioHistoryEntity
import com.example.domain.model.HistoryFilter
import com.example.domain.model.VoiceStyle
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.formatDuration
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
import com.example.ui.theme.StatusConnectedBg
import com.example.ui.theme.StatusDemo
import com.example.ui.theme.StatusDemoBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    items: List<AudioHistoryEntity>,
    filter: HistoryFilter,
    searchQuery: String,
    activePlayingId: Long?,
    onFilterChange: (HistoryFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onPlay: (AudioHistoryEntity) -> Unit,
    onLoadToEditor: (AudioHistoryEntity) -> Unit,
    onExportWav: (AudioHistoryEntity) -> Unit,
    onDelete: (AudioHistoryEntity) -> Unit,
    onGoToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(items, filter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        items.filter { item ->
            val matchFilter = when (filter) {
                HistoryFilter.ALL -> true
                HistoryFilter.BACKEND_DARIDJA -> !item.isScriptOnly && !item.isSystemPreview
                HistoryFilter.SYSTEM_PREVIEW -> item.isSystemPreview
                HistoryFilter.SCRIPTS -> item.isScriptOnly
            }
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.normalizedScript.lowercase().contains(q) ||
                item.engineName.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    val emptyPreviewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_empty)
    } else null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                StudioSectionHeader(
                    title = "Archives & historique local",
                    subtitle = "${items.size} entrée(s) stockée(s) localement sur l'appareil"
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = CreamSubtle
                        )
                    },
                    placeholder = { Text("Rechercher un script, produit ou moteur…") },
                    singleLine = true,
                    colors = beautizyFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HistoryFilter.entries) { chip ->
                        FilterChip(
                            selected = filter == chip,
                            onClick = { onFilterChange(chip) },
                            label = { Text(chip.label, style = MaterialTheme.typography.bodySmall) },
                            colors = beautizyChipColors()
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(
                        color = CoalCard,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CoalOutline, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_studio_empty,
                                contentDescription = stringResource(R.string.cd_empty_archive),
                                placeholder = emptyPreviewPainter,
                                error = emptyPreviewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.6f)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Text(
                                text = "Aucun enregistrement ici",
                                style = MaterialTheme.typography.titleMedium.copy(color = CreamIvory)
                            )
                            Text(
                                text = "Sauvegardez vos scripts daridja ou générez vos spots WAV depuis l'onglet Studio.",
                                style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                            )
                            Button(
                                onClick = onGoToStudio,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = CoalNoir
                                )
                            ) {
                                Text("Ouvrir le Studio")
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    HistoryCard(
                        item = item,
                        isCurrentlyPlaying = activePlayingId == item.id,
                        onPlay = { onPlay(item) },
                        onLoadToEditor = { onLoadToEditor(item) },
                        onExportWav = { onExportWav(item) },
                        onDelete = { onDelete(item) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun HistoryCard(
    item: AudioHistoryEntity,
    isCurrentlyPlaying: Boolean,
    onPlay: () -> Unit,
    onLoadToEditor: () -> Unit,
    onExportWav: () -> Unit,
    onDelete: () -> Unit
) {
    val style = VoiceStyle.fromId(item.voiceStyleId)
    val dateLabel = remember(item.createdAt) {
        SimpleDateFormat("dd MMM · HH:mm", Locale.FRANCE).format(Date(item.createdAt))
    }

    val (badgeLabel, badgeFg, badgeBg) = when {
        item.isScriptOnly -> Triple("SCRIPT", GoldChampagne, GoldContainer)
        item.isSystemPreview -> Triple("APERÇU SYSTÈME", StatusDemo, StatusDemoBg)
        else -> Triple("DARIDJA WAV", StatusConnected, StatusConnectedBg)
    }

    Surface(
        color = if (isCurrentlyPlaying) CoalCardHigh else CoalCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isCurrentlyPlaying) 1.5.dp else 1.dp,
                color = if (isCurrentlyPlaying) GoldPrimary else CoalOutline,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = badgeFg,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(color = CreamSubtle)
                )
            }

            Text(
                text = item.normalizedScript.ifBlank { item.originalScript },
                style = MaterialTheme.typography.bodyMedium.copy(color = CreamIvory),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = buildString {
                    append(style.shortTitle)
                    append(" · ")
                    append(item.engineName)
                    if (!item.isScriptOnly && item.durationMs > 0L) {
                        append(" · ")
                        append(formatDuration(item.durationMs))
                    }
                    if (!item.authorizedVoiceName.isNullOrBlank()) {
                        append(" · ")
                        append(item.authorizedVoiceName)
                    }
                },
                style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!item.isScriptOnly && !item.audioFilePath.isNullOrBlank()) {
                    Button(
                        onClick = onPlay,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = CoalNoir
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Écouter", style = MaterialTheme.typography.labelLarge)
                    }

                    IconButton(onClick = onExportWav) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = "Exporter en WAV",
                            tint = GoldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onLoadToEditor,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = CreamIvory,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Réutiliser", color = CreamIvory, style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Supprimer",
                        tint = CreamSubtle,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
