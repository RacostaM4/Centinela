package com.noctuasilens.centinela.ui.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.data.preferences.TravelModeCatalog
import com.noctuasilens.centinela.data.preferences.TravelModePreferences
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelModeSheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val shapes = NoctuaThemeTokens.shapes
    val context = LocalContext.current
    val haptics = rememberNoctuaHaptics()
    val prefs = remember(context) { TravelModePreferences(context.applicationContext) }
    var checkedIds by remember { mutableStateOf(prefs.loadCheckedIds()) }
    val items = TravelModeCatalog.items
    val completedCount = items.count { it.id in checkedIds }
    val progressFraction = if (items.isEmpty()) 0f else completedCount.toFloat() / items.size.toFloat()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun toggleItem(id: String) {
        haptics.subtlePress()
        val updated = if (id in checkedIds) checkedIds - id else checkedIds + id
        checkedIds = updated
        prefs.saveCheckedIds(updated)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = tr("Modo Viaje / Frontera", "Travel / Border Mode"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = tr(
                        "Checklist rápido de endurecimiento físico y digital antes de viajar, cruzar fronteras o dejar el equipo en reparación.",
                        "Quick physical and digital hardening checklist before traveling, crossing borders, or leaving your device for repair."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr("Progreso del checklist", "Checklist progress"),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "$completedCount / ${items.size}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (completedCount == items.size) colors.securityGreen else colors.accent
                    )
                }
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(shapes.pill),
                    color = if (completedCount == items.size) colors.securityGreen else colors.accent,
                    trackColor = colors.surfaceElevated
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { item ->
                    val isChecked = item.id in checkedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.surface)
                            .background(
                                if (isChecked) colors.accentSurface.copy(alpha = 0.55f)
                                else colors.surfaceElevated
                            )
                            .border(
                                1.dp,
                                if (isChecked) colors.accent.copy(alpha = 0.45f)
                                else colors.surfaceBorder,
                                shapes.surface
                            )
                            .clickable { toggleItem(item.id) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { toggleItem(item.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.accent,
                                uncheckedColor = colors.textMuted,
                                checkmarkColor = colors.onAccent
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = tr(item.titleEs, item.titleEn),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            Text(
                                text = tr(item.subtitleEs, item.subtitleEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.subtlePress()
                        checkedIds = emptySet()
                        prefs.reset()
                    },
                    modifier = Modifier.weight(1f),
                    shape = shapes.control,
                    border = BorderStroke(1.dp, colors.surfaceBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary)
                ) {
                    Text(text = tr("Reiniciar", "Reset"))
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = shapes.control,
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.accent)
                ) {
                    Text(text = tr("Listo", "Done"))
                }
            }
        }
    }
}
