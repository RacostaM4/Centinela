package com.noctuasilens.centinela.ui.dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.noctuaPressScale
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckDetailSheet(
    check: SecurityCheck,
    onDismiss: () -> Unit,
    onRemedyClick: (RemedyAction.OpenSettings) -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val uriHandler = LocalUriHandler.current
    val haptics = rememberNoctuaHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val (statusColor, statusIcon, statusText) = when (check.status) {
        CheckStatus.SECURE -> Triple(colors.securityGreen, Icons.Outlined.CheckCircle, tr("Protegido", "Protected"))
        CheckStatus.WARNING -> Triple(colors.securityAmber, Icons.Outlined.WarningAmber, tr("Atención", "Warning"))
        CheckStatus.DANGER -> Triple(colors.securityRed, Icons.Outlined.ErrorOutline, tr("Riesgo", "Risk"))
        CheckStatus.UNKNOWN -> Triple(colors.textMuted, Icons.Outlined.HelpOutline, tr("Sin datos", "No data"))
    }

    val diagnosisTextColor = when (check.status) {
        CheckStatus.SECURE -> colors.securityGreen
        CheckStatus.WARNING -> colors.securityAmber
        CheckStatus.DANGER -> colors.securityRed
        CheckStatus.UNKNOWN -> colors.textSecondary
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = statusText,
                        tint = statusColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = check.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${check.rank.localizedTitle(lang)} · $statusText",
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor
                    )
                }
            }

            HorizontalDivider(color = colors.subtleDivider, thickness = 0.75.dp)

            // Diagnóstico actual (verde si está bien, rojo si requiere corrección)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionHeading(title = tr("Diagnóstico actual", "Current diagnosis"))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(diagnosisTextColor.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            diagnosisTextColor.copy(alpha = 0.25f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = check.technicalDetails,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = diagnosisTextColor
                    )
                }
            }

            check.education?.let { edu ->
                SheetSection(
                    title = tr("¿Por qué importa?", "Why does it matter?"),
                    body = edu.whyItMatters
                )

                SheetSection(
                    title = tr("¿Qué verifica Centinela?", "What does Centinela check?"),
                    body = edu.whatWeCheck
                )

                if (edu.securityScale.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeading(
                            title = tr(
                                "Escala de seguridad (de menor a mayor)",
                                "Security scale (low to high)"
                            )
                        )

                        edu.securityScale.forEachIndexed { index, (methodTitle, explanation) ->
                            val isHighest = index == edu.securityScale.lastIndex
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${index + 1}. $methodTitle",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isHighest) colors.securityGreen else colors.textPrimary
                                )
                                Text(
                                    text = explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                if (check.recommendedApps.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeading(
                            title = tr(
                                "Apps recomendadas (puntos por privacidad)",
                                "Recommended apps (privacy points)"
                            )
                        )

                        check.recommendedApps.forEach { option ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surfaceCard)
                                    .border(
                                        1.dp,
                                        if (option.isInstalled) colors.securityGreen.copy(alpha = 0.45f)
                                        else colors.surfaceBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = option.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (option.isInstalled) colors.securityGreen.copy(alpha = 0.14f)
                                                else colors.accentSurface
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (option.isInstalled) {
                                                tr(
                                                    "Instalada · +${option.points} pts",
                                                    "Installed · +${option.points} pts"
                                                )
                                            } else option.tierLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (option.isInstalled) colors.securityGreen else colors.accent
                                        )
                                    }
                                }

                                Text(
                                    text = option.reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )

                                OutlinedButton(
                                    onClick = { runCatching { uriHandler.openUri(option.storeUrl) } },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = colors.accentSurface,
                                        contentColor = colors.accent
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tr(
                                            "Descargar verificado en ${option.storeLabel}",
                                            "Download verified on ${option.storeLabel}"
                                        ),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                if (check.status != CheckStatus.SECURE && edu.stepByStepFix.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeading(
                            title = tr(
                                "Cómo corregirlo paso a paso",
                                "How to fix it step by step"
                            )
                        )

                        edu.stepByStepFix.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(colors.accentSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.accent
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            if (check.status != CheckStatus.SECURE && check.remedyAction is RemedyAction.OpenSettings) {
                val action = check.remedyAction
                Button(
                    onClick = {
                        haptics.subtlePress()
                        onDismiss()
                        onRemedyClick(action)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .noctuaPressScale(),
                    shape = NoctuaThemeTokens.shapes.control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    color: Color = CentinelaThemeTokens.colors.accent
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            letterSpacing = 0.6.sp
        ),
        color = color
    )
}

@Composable
private fun SheetSection(
    title: String,
    body: String
) {
    val colors = CentinelaThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SectionHeading(title = title)
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}
