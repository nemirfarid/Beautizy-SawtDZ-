package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.ScriptCategory
import com.example.domain.model.ScriptLanguageMix
import com.example.domain.model.VoiceStyle
import com.example.ui.theme.CoalCard
import com.example.ui.theme.CoalCardHigh
import com.example.ui.theme.CoalNoir
import com.example.ui.theme.CoalOutline
import com.example.ui.theme.CreamIvory
import com.example.ui.theme.CreamMuted
import com.example.ui.theme.CreamSubtle
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScriptGeneratorSheet(
    initialStyle: VoiceStyle,
    onDismiss: () -> Unit,
    onGenerate: (
        category: ScriptCategory,
        style: VoiceStyle,
        languageMix: ScriptLanguageMix,
        productName: String,
        promoText: String,
        includeDelivery: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf(ScriptCategory.SERUM) }
    var style by remember { mutableStateOf(initialStyle) }
    var mix by remember { mutableStateOf(ScriptLanguageMix.MIX_FR_DZ) }
    var productName by remember { mutableStateOf("") }
    var promoText by remember { mutableStateOf("") }
    var includeDelivery by remember { mutableStateOf(true) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Générateur de scripts BEAUTIZY",
                        style = MaterialTheme.typography.headlineSmall.copy(color = CreamIvory)
                    )
                    Text(
                        text = "Composer local hors-ligne en daridja · 0 DA, aucune API payante",
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Catégorie produit", style = MaterialTheme.typography.labelLarge.copy(color = GoldPrimary))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScriptCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, style = MaterialTheme.typography.bodySmall) },
                            colors = beautizyChipColors()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Mélange linguistique", style = MaterialTheme.typography.labelLarge.copy(color = GoldPrimary))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScriptLanguageMix.entries.forEach { lm ->
                        FilterChip(
                            selected = mix == lm,
                            onClick = { mix = lm },
                            label = { Text(lm.label, style = MaterialTheme.typography.bodySmall) },
                            colors = beautizyChipColors()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Ton de la voix", style = MaterialTheme.typography.labelLarge.copy(color = GoldPrimary))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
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
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Nom du produit (optionnel)") },
                placeholder = { Text("Ex : Sérum Éclat Or 30ml") },
                singleLine = true,
                colors = beautizyFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = promoText,
                onValueChange = { promoText = it },
                label = { Text("Offre / Prix (optionnel)") },
                placeholder = { Text("Ex : -20% ou 2800 DA") },
                singleLine = true,
                colors = beautizyFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Inclure livraison 58 wilayas",
                        style = MaterialTheme.typography.titleSmall.copy(color = CreamIvory)
                    )
                    Text(
                        text = "Ajoute automatiquement la mention de livraison DZ",
                        style = MaterialTheme.typography.bodySmall.copy(color = CreamSubtle)
                    )
                }
                Switch(
                    checked = includeDelivery,
                    onCheckedChange = { includeDelivery = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CoalNoir,
                        checkedTrackColor = GoldPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onGenerate(category, style, mix, productName, promoText, includeDelivery)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = CoalNoir
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_generate_script_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Composer et insérer le script",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun beautizyChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = CoalCardHigh,
    labelColor = CreamMuted,
    selectedContainerColor = GoldContainer,
    selectedLabelColor = GoldPrimary
)

@Composable
fun beautizyFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = CoalOutline,
    focusedLabelColor = GoldPrimary,
    unfocusedLabelColor = CreamSubtle,
    cursorColor = GoldPrimary,
    focusedTextColor = CreamIvory,
    unfocusedTextColor = CreamIvory,
    focusedPlaceholderColor = CreamSubtle.copy(alpha = 0.6f),
    unfocusedPlaceholderColor = CreamSubtle.copy(alpha = 0.6f)
)
