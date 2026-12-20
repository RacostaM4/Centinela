package com.noctuasilens.centinela.ui.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

@Composable
fun RankHeader(
    report: AuditReport,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val progress = if (report.maxPoints > 0) {
        report.earnedPoints.toFloat() / report.maxPoints.toFloat()
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        label = "scoreProgressAnimation"
    )

    val completedLevel = AuditEngine.resolveCompletedRankLevel(report.checks)
    val rankLabel = if (completedLevel >= 1) {
        val rankTitle = UserRank.fromLevel(completedLevel).localizedTitle(lang)
        tr("Rango $rankTitle", "$rankTitle Rank")
    } else {
        tr("Iniciando en Polluelo", "Starting at Fledgling")
    }

    val accentColor = if (report.isRankCompleted) colors.securityGreen else colors.accent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(
                        "ÍNDICE DE DEFENSA · ${rankLabel.uppercase()}",
                        "DEFENSE INDEX · ${rankLabel.uppercase()}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accent,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tr("Postura de Seguridad", "Security Posture"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accentSurface)
                    .border(1.dp, colors.accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = tr(
                "Puntuación ponderada según la criticidad real de cada control en tu dispositivo.",
                "Score weighted by the real-world criticality of each control on your device."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = tr(
                    "${report.earnedPoints} de ${report.maxPoints} pts (${report.passedChecks}/${report.totalChecks} controles)",
                    "${report.earnedPoints} of ${report.maxPoints} pts (${report.passedChecks}/${report.totalChecks} checks)"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Text(
                text = "${report.securityScore}%",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = accentColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = accentColor,
            trackColor = colors.surfaceElevated,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusPill(
                label = tr(
                    "${report.passedChecks} Protegidos",
                    "${report.passedChecks} Protected"
                ),
                color = colors.securityGreen,
                modifier = Modifier.weight(1f)
            )
            if (report.warningChecks > 0) {
                StatusPill(
                    label = tr(
                        "${report.warningChecks} Atención",
                        "${report.warningChecks} Warning"
                    ),
                    color = colors.securityAmber,
                    modifier = Modifier.weight(1f)
                )
            }
            if (report.dangerChecks > 0) {
                StatusPill(
                    label = tr(
                        "${report.dangerChecks} Riesgos",
                        "${report.dangerChecks} Risks"
                    ),
                    color = colors.securityRed,
                    modifier = Modifier.weight(1f)
                )
            }
            if (report.warningChecks == 0 && report.dangerChecks == 0) {
                StatusPill(
                    label = tr("Sin alertas", "No alerts"),
                    color = colors.textMuted,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}
