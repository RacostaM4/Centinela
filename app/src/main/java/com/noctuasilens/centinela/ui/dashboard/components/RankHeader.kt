package com.noctuasilens.centinela.ui.dashboard.components

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaGroupedSurface
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.NoctuaTacticalGauge
import com.noctuasilens.core.design.designsystem.NoctuaThinProgressBar
import com.noctuasilens.core.design.designsystem.formatNoctuaLabel
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankHeader(
    report: AuditReport,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val typography = NoctuaThemeTokens.typography
    val lang = LocalAppLanguage.current
    val haptics = rememberNoctuaHaptics()
    var showScoringInfo by rememberSaveable { mutableStateOf(false) }

    val progress = if (report.maxPoints > 0) {
        report.earnedPoints.toFloat() / report.maxPoints.toFloat()
    } else 0f

    val completedLevel = AuditEngine.resolveCompletedRankLevel(report.checks)
    val shortRankTitle = if (completedLevel >= 1) {
        UserRank.fromLevel(completedLevel).localizedTitle(lang)
    } else {
        UserRank.POLLUELO.localizedTitle(lang)
    }
    val rankLabel = if (completedLevel >= 1) {
        tr("Rango $shortRankTitle", "$shortRankTitle Rank")
    } else {
        tr("Iniciando en Polluelo", "Starting at Fledgling")
    }
    val isTactical = NoctuaThemeTokens.personality == NoctuaPersonality.TACTICAL

    if (showScoringInfo) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showScoringInfo = false },
            sheetState = sheetState,
            containerColor = colors.surfaceCard,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("Puntuación ponderada", "Weighted scoring"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = tr(
                        "Cada control tiene un peso según su impacto real frente a amenazas físicas, de red y de aplicaciones en tu dispositivo.",
                        "Each check carries a weight based on its real-world impact against physical, network, and app threats on your device."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = tr(
                        "Controles críticos como bloqueo de pantalla, cifrado o depuración USB aportan más puntos que ajustes complementarios. Completar los controles de un nivel desbloquea el siguiente rango.",
                        "Critical controls such as screen lock, encryption, or USB debugging contribute more points than complementary settings. Completing a tier's controls unlocks the next rank."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
    }

    if (isTactical) {
        NoctuaGroupedSurface(modifier = modifier) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) {
                            haptics.subtlePress()
                            showScoringInfo = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = tr(
                            "Cómo funciona la puntuación",
                            "How scoring works"
                        ),
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }

                NoctuaTacticalGauge(
                    progress = progress,
                    scorePercent = report.securityScore,
                    pointsLabel = "${report.earnedPoints} / ${report.maxPoints} pts",
                    rankTitle = shortRankTitle,
                    accentColor = colors.accent,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    } else {
        NoctuaGroupedSurface(modifier = modifier) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatNoctuaLabel(rankLabel),
                        style = typography.sectionLabel,
                        color = colors.textMuted
                    )

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                haptics.subtlePress()
                                showScoringInfo = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = tr(
                                "Cómo funciona la puntuación",
                                "How scoring works"
                            ),
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = tr("Postura de Seguridad", "Security Posture"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${report.securityScore}%",
                        style = typography.metricHero,
                        color = colors.accent
                    )
                    Text(
                        text = "${report.earnedPoints} / ${report.maxPoints} pts",
                        style = typography.tabularMeta,
                        color = colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                NoctuaThinProgressBar(
                    progress = progress,
                    color = colors.accent
                )
            }
        }
    }
}
