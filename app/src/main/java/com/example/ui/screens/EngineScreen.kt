package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.WifiFind
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.license.ModelCatalog
import com.example.domain.model.BackendAdapter
import com.example.domain.model.ConnectionStatus
import com.example.domain.model.EngineConfig
import com.example.domain.model.EngineModelSpec
import com.example.domain.model.LicenseStatus
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CoalCard
import com.example.ui.theme.CoalCardHigh
import com.example.ui.theme.CoalNoir
import com.example.ui.theme.CoalOutline
import com.example.ui.theme.CreamIvory
import com.example.ui.theme.CreamMuted
import com.example.ui.theme.CreamSubtle
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.StatusConnected
import com.example.ui.theme.StatusConnectedBg
import com.example.ui.theme.StatusDemo
import com.example.ui.theme.StatusDemoBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngineScreen(
    config: EngineConfig,
    connectionStatus: ConnectionStatus,
    onSaveAndTest: (
        url: String,
        token: String,
        adapter: BackendAdapter,
        modelId: String
    ) -> Unit,
    onSelectModel: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var endpointUrl by remember { mutableStateOf(config.endpointUrl) }
    var bearerToken by remember { mutableStateOf(config.bearerToken) }
    var selectedAdapter by remember { mutableStateOf(config.adapter) }
    var selectedModelId by remember { mutableStateOf(config.selectedModelId) }
    var expandedGuideStep by remember { mutableStateOf<Int?>(0) }

    LaunchedEffect(config.endpointUrl, config.adapter, config.selectedModelId) {
        if (endpointUrl.isEmpty() && config.endpointUrl.isNotEmpty()) {
            endpointUrl = config.endpointUrl
        }
        selectedAdapter = config.adapter
        selectedModelId = config.selectedModelId
    }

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
            // 1. Live Backend Configuration
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Connexion au moteur vocal",
                    subtitle = "Backend local gratuit ou endpoint Hugging Face (0 clé payante requise)"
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Status Banner
                        ConnectionBanner(connectionStatus)

                        Text(
                            text = "Type de connecteur",
                            style = MaterialTheme.typography.labelLarge.copy(color = GoldPrimary)
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BackendAdapter.entries.forEach { adapter ->
                                FilterChip(
                                    selected = selectedAdapter == adapter,
                                    onClick = { selectedAdapter = adapter },
                                    label = {
                                        Text(
                                            text = adapter.label,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    colors = beautizyChipColors()
                                )
                            }
                        }
                        Text(
                            text = selectedAdapter.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                        )

                        OutlinedTextField(
                            value = endpointUrl,
                            onValueChange = { endpointUrl = it },
                            label = { Text("URL du backend TTS") },
                            placeholder = { Text(selectedAdapter.exampleUrl) },
                            singleLine = true,
                            colors = beautizyFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backend_url_input")
                        )

                        if (endpointUrl.startsWith("http://", ignoreCase = true)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = StatusDemo,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "HTTP local détecté (recommandé uniquement sur votre réseau privé). Utilisez HTTPS à distance.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = StatusDemo)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = bearerToken,
                            onValueChange = { bearerToken = it },
                            label = { Text("Token Bearer / Hugging Face (optionnel)") },
                            placeholder = { Text("Inutile pour un serveur local") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = CreamSubtle,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = beautizyFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                onSaveAndTest(endpointUrl, bearerToken, selectedAdapter, selectedModelId)
                            },
                            enabled = connectionStatus !is ConnectionStatus.Checking,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = CoalNoir
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("test_connection_button")
                        ) {
                            if (connectionStatus is ConnectionStatus.Checking) {
                                CircularProgressIndicator(
                                    color = CoalNoir,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Test en cours…")
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.WifiFind,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Enregistrer & Tester la connexion",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 2. Verified License Audit for requested Daridja TTS Models
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Audit des modèles & licences",
                    subtitle = "Vérifié avant toute exploitation commerciale BEAUTIZY"
                )

                ModelCatalog.models.forEach { model ->
                    ModelAuditCard(
                        model = model,
                        selected = selectedModelId == model.id,
                        onSelect = {
                            selectedModelId = model.id
                            onSelectModel(model.id)
                            onNotify("${model.displayName} sélectionné.")
                        }
                    )
                }
            }

            // 3. Installation & Test Guide
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Guide d'installation & de test",
                    subtitle = "Fichiers backend fournis dans le dossier docs/ du projet"
                )

                val steps = listOf(
                    GuideStep(
                        title = "1. Installer le backend Python gratuit",
                        description = "Sur un PC (Linux/Windows/Mac) ou un notebook Colab gratuit, installez les dépendances de docs/requirements.txt.",
                        command = "pip install -r docs/requirements.txt"
                    ),
                    GuideStep(
                        title = "2. Choisir le modèle selon la licence",
                        description = "Pour un usage commercial BEAUTIZY à 0 DA, privilégiez Hadra-TTS-piper (MIT, CPU léger) ou KasbahTTS-V0 (MIT, GPU recommandé). N'utilisez pas EL-HARRACHI-Lite ni Hadra-TTS-xtts en production commerciale sans licence écrite.",
                        command = "export BEAUTIZY_MODEL=hadra_tts_piper"
                    ),
                    GuideStep(
                        title = "3. Démarrer le serveur FastAPI séparé",
                        description = "Lancez le serveur local sur le port 8000. Utilisez l'IP locale de votre PC dans le champ URL ci-dessus.",
                        command = "uvicorn docs.beautizy_tts_server:app --host 0.0.0.0 --port 8000"
                    ),
                    GuideStep(
                        title = "4. Vérifier la santé & tester l'audio WAV",
                        description = "Vérifiez /health puis cliquez « Enregistrer & Tester la connexion » dans l'app. Une fois le badge vert CONNECTÉ affiché, chaque génération produit un vrai WAV 16-bit exploitable en montage vidéo.",
                        command = "curl http://localhost:8000/health"
                    )
                )

                steps.forEachIndexed { idx, step ->
                    GuideStepCard(
                        step = step,
                        expanded = expandedGuideStep == idx,
                        onToggle = {
                            expandedGuideStep = if (expandedGuideStep == idx) null else idx
                        },
                        onCopy = { cmd ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Commande BEAUTIZY", cmd))
                            onNotify("Commande copiée.")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectionBanner(status: ConnectionStatus) {
    val (bg, fg, title, subtitle) = when (status) {
        ConnectionStatus.Disconnected -> Quad(
            StatusDemoBg, StatusDemo,
            "Mode démonstration (déconnecté)",
            "Configurez une URL FastAPI locale ou Hugging Face pour générer une vraie voix daridja."
        )
        ConnectionStatus.Checking -> Quad(
            CoalCardHigh, GoldChampagne,
            "Vérification du serveur…",
            "Test de joignabilité et mesure de latence."
        )
        is ConnectionStatus.Connected -> Quad(
            StatusConnectedBg, StatusConnected,
            "Connecté · ${status.engineName} (${status.latencyMs} ms)",
            "${if (status.isHttps) "HTTPS sécurisé" else "HTTP local"} · ${status.capabilitiesNote}"
        )
        is ConnectionStatus.Error -> Quad(
            StatusErrorBg, StatusError,
            "Connexion impossible",
            status.message
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, fg.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (status is ConnectionStatus.Connected) {
                    Icons.Outlined.CheckCircle
                } else {
                    Icons.Rounded.WarningAmber
                },
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(color = fg),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted)
                )
            }
        }
    }
}

@Composable
private fun ModelAuditCard(
    model: EngineModelSpec,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val isCommercialOk = model.licenseStatus == LicenseStatus.COMMERCIAL_PERMITTED_WITH_NOTICE
    val badgeFg = if (isCommercialOk) StatusConnected else StatusError
    val badgeBg = if (isCommercialOk) StatusConnectedBg else StatusErrorBg
    val badgeText = if (isCommercialOk) "USAGE COMMERCIAL (MIT)" else "NON COMMERCIAL UNIQUEMENT"

    Surface(
        onClick = onSelect,
        color = if (selected) CoalCardHigh else CoalCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) GoldPrimary else CoalOutline,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("model_card_${model.id}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Policy,
                        contentDescription = null,
                        tint = if (selected) GoldPrimary else CreamMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = model.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = CreamIvory,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selected) {
                    Text(
                        text = "SÉLECTIONNÉ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GoldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "$badgeText · ${model.licenseName}",
                    style = MaterialTheme.typography.labelSmall.copy(color = badgeFg),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(
                text = "${model.repoId} — ${model.architecture}",
                style = MaterialTheme.typography.labelMedium.copy(color = GoldChampagne)
            )

            Text(
                text = model.commercialVerdict,
                style = MaterialTheme.typography.bodySmall.copy(color = CreamIvory)
            )

            Text(
                text = "${model.details} · Matériel : ${model.hardwareNote}",
                style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
            )
        }
    }
}

private data class GuideStep(
    val title: String,
    val description: String,
    val command: String
)

@Composable
private fun GuideStepCard(
    step: GuideStep,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCopy: (String) -> Unit
) {
    Surface(
        onClick = onToggle,
        color = CoalCard,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CoalOutline, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleSmall.copy(color = CreamIvory),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Réduire" else "Développer",
                    tint = GoldPrimary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted)
                    )
                    Surface(
                        color = CoalNoir,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CoalOutline, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = step.command,
                                style = MaterialTheme.typography.labelMedium.copy(color = GoldChampagne),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onCopy(step.command) }) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copier la commande",
                                    tint = CreamMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
