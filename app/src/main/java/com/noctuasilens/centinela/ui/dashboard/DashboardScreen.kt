package com.noctuasilens.centinela.ui.dashboard

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.PhonelinkLock
import androidx.compose.material.icons.outlined.WifiLock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.ui.dashboard.components.CheckDetailSheet
import com.noctuasilens.centinela.ui.dashboard.components.RankHeader
import com.noctuasilens.centinela.ui.dashboard.components.SecurityCheckCard
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

private enum class AuditSectionGroup(
    val titleEs: String,
    val titleEn: String,
    val subtitleEs: String,
    val subtitleEn: String,
    val icon: ImageVector
) {
    DEVICE_AND_SCREEN(
        titleEs = "Dispositivo Físico y Pantalla",
        titleEn = "Physical Device & Screen",
        subtitleEs = "Bloqueo, cifrado local y privacidad frente a acceso físico.",
        subtitleEn = "Locking, local encryption, and privacy against physical access.",
        icon = Icons.Outlined.PhonelinkLock
    ),
    ACCOUNTS_AND_AUTH(
        titleEs = "Cuentas, Claves y Respaldo",
        titleEn = "Accounts, Keys & Backup",
        subtitleEs = "Gestores de contraseñas, segundo factor 2FA y nube cifrada.",
        subtitleEn = "Password managers, two-factor auth (2FA), and encrypted cloud.",
        icon = Icons.Outlined.Key
    ),
    NETWORK_AND_CONNECTIONS(
        titleEs = "Red y Conexiones",
        titleEn = "Network & Connections",
        subtitleEs = "Cifrado DNS, tráfico en tránsito y radios inalámbricos.",
        subtitleEn = "DNS encryption, traffic in transit, and wireless radios.",
        icon = Icons.Outlined.WifiLock
    ),
    APPS_AND_PERMISSIONS(
        titleEs = "Aplicaciones y Permisos",
        titleEn = "Apps & Permissions",
        subtitleEs = "Permisos sensibles, instalación externa y accesibilidad.",
        subtitleEn = "Sensitive permissions, sideloading, and accessibility.",
        icon = Icons.Outlined.Apps
    ),
    SYSTEM_AND_HABIT(
        titleEs = "Integridad del Sistema y Hábito",
        titleEn = "System Integrity & Habit",
        subtitleEs = "Actualizaciones, puertos de depuración, integridad y constancia.",
        subtitleEn = "Updates, debugging ports, integrity, and consistency.",
        icon = Icons.Outlined.AdminPanelSettings
    )
}

private fun sectionForCategory(category: CheckCategory): AuditSectionGroup = when (category) {
    CheckCategory.PHYSICAL_DEVICE,
    CheckCategory.STORAGE_ENCRYPTION,
    CheckCategory.LOCKSCREEN_PRIVACY,
    CheckCategory.SESSION_TIMEOUT -> AuditSectionGroup.DEVICE_AND_SCREEN

    CheckCategory.IDENTITY_CREDENTIALS,
    CheckCategory.TWO_FACTOR_AUTH,
    CheckCategory.ENCRYPTED_STORAGE -> AuditSectionGroup.ACCOUNTS_AND_AUTH

    CheckCategory.NETWORK_PRIVACY,
    CheckCategory.NETWORK_TUNNEL,
    CheckCategory.WIRELESS_SURFACE,
    CheckCategory.PRIVATE_BROWSER -> AuditSectionGroup.NETWORK_AND_CONNECTIONS

    CheckCategory.APP_PERMISSIONS,
    CheckCategory.APP_INSTALLATION,
    CheckCategory.ACCESSIBILITY_GUARD,
    CheckCategory.PRIVATE_KEYBOARD -> AuditSectionGroup.APPS_AND_PERMISSIONS

    CheckCategory.DEVELOPMENT_INTERFACE,
    CheckCategory.SYSTEM_INTEGRITY,
    CheckCategory.OS_INTEGRITY,
    CheckCategory.DIGITAL_HABIT -> AuditSectionGroup.SYSTEM_AND_HABIT
}

private enum class AuditFilter(val labelEs: String, val labelEn: String) {
    ALL("Todos", "All"),
    PENDING("Pendientes", "Pending"),
    SECURE("Protegidos", "Protected")
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onRemedyClick: (Context, RemedyAction.OpenSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    var selectedCheckId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeFilter by rememberSaveable { mutableStateOf(AuditFilter.ALL) }

    val selectedCheck = (uiState as? DashboardUiState.Success)
        ?.report
        ?.checks
        ?.firstOrNull { it.id == selectedCheckId }

    selectedCheck?.let { check ->
        CheckDetailSheet(
            check = check,
            onDismiss = { selectedCheckId = null },
            onRemedyClick = { action -> onRemedyClick(context, action) }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        when (uiState) {
            is DashboardUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = tr(
                            "Auditando configuración del dispositivo...",
                            "Auditing device configuration..."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            is DashboardUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tr(
                            "No se pudo completar el diagnóstico",
                            "Could not complete diagnosis"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            is DashboardUiState.Success -> {
                val filteredChecks = remember(uiState.report.checks, activeFilter) {
                    when (activeFilter) {
                        AuditFilter.ALL -> uiState.report.checks
                        AuditFilter.PENDING -> uiState.report.checks.filter {
                            it.status != CheckStatus.SECURE || it.resolvedEarnedPoints < it.pointsWeight
                        }
                        AuditFilter.SECURE -> uiState.report.checks.filter {
                            it.status == CheckStatus.SECURE
                        }
                    }
                }
                val groupedBySection = remember(filteredChecks) {
                    val map = filteredChecks.groupBy { sectionForCategory(it.category) }
                    AuditSectionGroup.entries.mapNotNull { group ->
                        val items = map[group]?.sortedByDescending { it.pointsWeight }
                        if (items.isNullOrEmpty()) null else group to items
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "rank_header") {
                        RankHeader(report = uiState.report)
                    }

                    item(key = "filter_bar") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AuditFilter.entries.forEach { filter ->
                                val isSelected = activeFilter == filter
                                val count = when (filter) {
                                    AuditFilter.ALL -> uiState.report.totalChecks
                                    AuditFilter.PENDING -> uiState.report.checks.count {
                                        it.status != CheckStatus.SECURE || it.resolvedEarnedPoints < it.pointsWeight
                                    }
                                    AuditFilter.SECURE -> uiState.report.passedChecks
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) colors.accentSurface else colors.surfaceCard)
                                        .border(
                                            1.dp,
                                            if (isSelected) colors.accent else colors.surfaceBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { activeFilter = filter }
                                        .padding(vertical = 8.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${tr(filter.labelEs, filter.labelEn)} ($count)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) colors.accent else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    groupedBySection.forEach { (section, checks) ->
                        val earnedSectionPts = checks.sumOf { it.resolvedEarnedPoints }
                        val maxSectionPts = checks.sumOf { it.pointsWeight }
                        val allPassed = earnedSectionPts == maxSectionPts

                        item(key = "section_${section.name}") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.accentSurface)
                                        .border(1.dp, colors.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr(section.titleEs, section.titleEn),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = tr(section.subtitleEs, section.subtitleEn),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.textMuted
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = "$earnedSectionPts/$maxSectionPts pts",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (allPassed) colors.securityGreen else colors.accent
                                )
                            }
                        }

                        items(
                            items = checks,
                            key = { it.id }
                        ) { check ->
                            SecurityCheckCard(
                                check = check,
                                onCardClick = { selectedCheckId = check.id },
                                onRemedyClick = { action ->
                                    onRemedyClick(context, action)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
