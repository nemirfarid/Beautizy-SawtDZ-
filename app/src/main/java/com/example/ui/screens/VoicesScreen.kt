package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AuthorizedVoiceEntity
import com.example.domain.model.VoiceStyle
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.VoiceStyleEmblem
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VoicesScreen(
    voices: List<AuthorizedVoiceEntity>,
    onAddVoice: (
        name: String,
        style: VoiceStyle,
        speakerId: String,
        refUri: String?,
        refLabel: String?,
        consentNote: String
    ) -> Unit,
    onToggleActive: (AuthorizedVoiceEntity) -> Unit,
    onDeleteVoice: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddSheet by remember { mutableStateOf(false) }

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
                    title = "Coffre de voix autorisées",
                    subtitle = "Conservez la même identité vocale sur toutes vos pubs BEAUTIZY"
                )
            }

            item {
                Surface(
                    color = CoalCard,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Éthique & droits : n'enregistrez que des voix disposant d'une autorisation écrite explicite ou d'un identifiant de modèle autorisé pour votre campagne.",
                            style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted)
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { showAddSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = CoalNoir
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_authorized_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajouter une voix autorisée", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (voices.isEmpty()) {
                item {
                    Surface(
                        color = CoalCard,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CoalOutline, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RecordVoiceOver,
                                contentDescription = null,
                                tint = GoldPrimary.copy(alpha = 0.7f),
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Aucune voix signature enregistrée",
                                style = MaterialTheme.typography.titleMedium.copy(color = CreamIvory)
                            )
                            Text(
                                text = "Ajoutez une voix autorisée (ID speaker backend ou extrait WAV de référence) afin de garder une cohérence sonore d'une publicité à l'autre.",
                                style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                            )
                        }
                    }
                }
            } else {
                items(voices, key = { it.id }) { voice ->
                    AuthorizedVoiceCard(
                        voice = voice,
                        onToggleActive = { onToggleActive(voice) },
                        onDelete = { onDeleteVoice(voice.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showAddSheet) {
        AddAuthorizedVoiceSheet(
            onDismiss = { showAddSheet = false },
            onConfirm = { name, style, speakerId, refUri, refLabel, consent ->
                onAddVoice(name, style, speakerId, refUri, refLabel, consent)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun AuthorizedVoiceCard(
    voice: AuthorizedVoiceEntity,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    val style = VoiceStyle.fromId(voice.voiceStyleId)
    val dateStr = remember(voice.consentConfirmedAt) {
        SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(voice.consentConfirmedAt))
    }

    Surface(
        color = if (voice.isActive) CoalCardHigh else CoalCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (voice.isActive) 1.5.dp else 1.dp,
                color = if (voice.isActive) GoldPrimary else CoalOutline,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VoiceStyleEmblem(style = style, selected = voice.isActive)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = voice.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = CreamIvory,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = style.title,
                        style = MaterialTheme.typography.bodySmall.copy(color = GoldChampagne)
                    )
                }
                if (voice.isActive) {
                    Surface(
                        color = StatusConnectedBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = StatusConnected,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (voice.backendSpeakerId.isNotBlank()) {
                Text(
                    text = "ID locuteur backend : ${voice.backendSpeakerId}",
                    style = MaterialTheme.typography.labelMedium.copy(color = CreamMuted)
                )
            }
            if (!voice.referenceAudioLabel.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AudioFile,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Extrait de référence : ${voice.referenceAudioLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "Autorisation attestée le $dateStr · ${voice.licenseOrConsentNote}",
                style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleActive,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (voice.isActive) StatusConnected else GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (voice.isActive) "Détacher du studio" else "Utiliser dans le studio",
                        color = if (voice.isActive) CreamIvory else GoldPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Supprimer cette voix",
                        tint = CreamSubtle,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddAuthorizedVoiceSheet(
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        style: VoiceStyle,
        speakerId: String,
        refUri: String?,
        refLabel: String?,
        consentNote: String
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var style by remember { mutableStateOf(VoiceStyle.ELEGANTE) }
    var speakerId by remember { mutableStateOf("") }
    var consentNote by remember { mutableStateOf("Contrat voix off signé / licence modèle conforme") }
    var consentChecked by remember { mutableStateOf(false) }
    var refUri by remember { mutableStateOf<Uri?>(null) }
    var refLabel by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            refUri = uri
            refLabel = uri.lastPathSegment?.substringAfterLast('/') ?: "extrait_audio.wav"
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CoalCard,
        contentColor = CreamIvory
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Nouvelle identité vocale autorisée",
                style = MaterialTheme.typography.headlineSmall.copy(color = CreamIvory)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom de la voix signature *") },
                placeholder = { Text("Ex : Amira — Voix BEAUTIZY Or") },
                singleLine = true,
                colors = beautizyFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Style associé", style = MaterialTheme.typography.labelLarge.copy(color = GoldPrimary))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VoiceStyle.entries.forEach { st ->
                        FilterChip(
                            selected = style == st,
                            onClick = { style = st },
                            label = { Text(st.shortTitle, style = MaterialTheme.typography.bodySmall) },
                            colors = beautizyChipColors()
                        )
                    }
                }
            }

            OutlinedTextField(
                value = speakerId,
                onValueChange = { speakerId = it },
                label = { Text("ID locuteur backend (optionnel)") },
                placeholder = { Text("Ex : beautizy_amira_v1") },
                singleLine = true,
                colors = beautizyFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { audioPicker.launch(arrayOf("audio/wav", "audio/x-wav", "audio/mpeg")) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AudioFile,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = refLabel ?: "Importer un extrait WAV autorisé (optionnel)",
                    color = if (refLabel != null) CreamIvory else GoldPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedTextField(
                value = consentNote,
                onValueChange = { consentNote = it },
                label = { Text("Référence d'autorisation / licence") },
                colors = beautizyFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = consentChecked,
                    onCheckedChange = { consentChecked = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = GoldPrimary,
                        checkmarkColor = CoalNoir,
                        uncheckedColor = CreamSubtle
                    ),
                    modifier = Modifier.testTag("voice_consent_checkbox")
                )
                Text(
                    text = "J'atteste détenir l'autorisation écrite de la personne ou la licence commerciale appropriée pour cette voix.",
                    style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted)
                )
            }

            Button(
                onClick = {
                    onConfirm(name, style, speakerId, refUri?.toString(), refLabel, consentNote)
                },
                enabled = name.isNotBlank() && consentChecked,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = CoalNoir
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_add_voice_button")
            ) {
                Text("Enregistrer dans le coffre", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
