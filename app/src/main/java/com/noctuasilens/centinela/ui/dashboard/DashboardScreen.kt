package com.noctuasilens.centinela.ui.dashboard

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.ui.dashboard.components.CheckDetailSheet
import com.noctuasilens.centinela.ui.dashboard.components.RankHeader
import com.noctuasilens.centinela.ui.dashboard.components.SecurityCheckRow
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaGroupedSurface
import com.noctuasilens.core.design.designsystem.NoctuaListRow
import com.noctuasilens.core.design.designsystem.NoctuaMotion
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.NoctuaSectionHeader
import com.noctuasilens.core.design.designsystem.NoctuaSegmentedFilter
import com.noctuasilens.core.design.designsystem.NoctuaSurfaceDivider
import com.noctuasilens.core.design.designsystem.noctuaSpotlightTarget
import com.noctuasilens.core.design.designsystem.rememberAnimationsEnabled

private enum class AuditSectionGroup(
    val titleEs: String,
    val titleEn: String
) {
    DEVICE_AND_SCREEN(
        titleEs = "Dispositivo Físico y Pantalla",
        titleEn = "Physical Device & Screen"
    ),
    ACCOUNTS_AND_AUTH(
        titleEs = "Cuentas, Claves y Respaldo",
        titleEn = "Accounts, Keys & Backup"
    ),
    NETWORK_AND_CONNECTIONS(
        titleEs = "Red y Conexiones",
        titleEn = "Network & Connections"
    ),
    APPS_AND_PERMISSIONS(
        titleEs = "Aplicaciones y Permisos",
        titleEn = "Apps & Permissions"
    ),
    SYSTEM_AND_HABIT(
        titleEs = "Integridad del Sistema y Hábito",
        titleEn = "System Integrity & Habit"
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

private enum class AuditFilter {
    ALL,
    PENDING,
    SECURE
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onRemedyClick: (Context, RemedyAction.OpenSettings) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    onOpenApkInspector: () -> Unit = {},
    onOpenTravelMode: () -> Unit = {}
) {
    val colors = CentinelaThemeTokens.colors
    val spacing = NoctuaThemeTokens.spacing
    val isTactical = NoctuaThemeTokens.personality == NoctuaPersonality.TACTICAL
    val context = LocalContext.current
    val animationsEnabled = rememberAnimationsEnabled()
    var selectedCheckId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeFilter by rememberSaveable { mutableStateOf(AuditFilter.ALL) }
    var collapsedSections by rememberSaveable { mutableStateOf(emptySet<String>()) }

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
            .background(Color.Transparent)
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
                        AuditFilter.PENDING -> uiState.report.checks.filter { it.isPending }
                        AuditFilter.SECURE -> uiState.report.checks.filter { it.isProtected }
                    }
                }
                val groupedBySection = remember(filteredChecks) {
                    val map = filteredChecks.groupBy { sectionForCategory(it.category) }
                    AuditSectionGroup.entries.mapNotNull { group ->
                        val items = map[group]?.sortedByDescending { it.pointsWeight }
                        if (items.isNullOrEmpty()) null else group to items
                    }
                }

                val filterOptions = if (isTactical) {
                    listOf(
                        tr("Todos", "All"),
                        tr("Pendientes", "Pending"),
                        tr("Protegidos", "Protected")
                    )
                } else {
                    listOf(
                        "${tr("Todos", "All")} (${uiState.report.totalChecks})",
                        "${tr("Pendientes", "Pending")} (${uiState.report.pendingChecks})",
                        "${tr("Protegidos", "Protected")} (${uiState.report.passedChecks})"
                    )
                }
                val filterBadgeCounts = if (isTactical) {
                    listOf(
                        uiState.report.totalChecks,
                        uiState.report.pendingChecks,
                        uiState.report.passedChecks
                    )
                } else null
                val filterBadgeColors = if (isTactical) {
                    listOf(
                        colors.accent,
                        colors.securityAmber,
                        colors.securityGreen
                    )
                } else null
                val selectedFilterIndex = AuditFilter.entries.indexOf(activeFilter).coerceAtLeast(0)

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = spacing.screenHorizontal,
                        end = spacing.screenHorizontal,
                        top = 14.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item(key = "rank_header") {
                        RankHeader(
                            report = uiState.report,
                            modifier = Modifier.noctuaSpotlightTarget("spotlight_posture")
                        )
                    }

                    item(key = "filter_bar") {
                        NoctuaSegmentedFilter(
                            options = filterOptions,
                            selectedIndex = selectedFilterIndex,
                            onOptionSelected = { index ->
                                activeFilter = AuditFilter.entries[index]
                            },
                            badgeCounts = filterBadgeCounts,
                            badgeColors = filterBadgeColors,
                            modifier = Modifier.noctuaSpotlightTarget("spotlight_filters")
                        )
                    }

                    item(key = "local_tools") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            NoctuaSectionHeader(
                                title = tr("Herramientas locales", "Local tools")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            NoctuaGroupedSurface {
                                NoctuaListRow(
                                    title = tr("Inspector APK", "APK Inspector"),
                                    subtitle = tr(
                                        "Analiza permisos, firma SHA-256 y riesgo offline.",
                                        "Inspect permissions, SHA-256 signature & risk offline."
                                    ),
                                    icon = Icons.Outlined.Description,
                                    iconTint = colors.accent,
                                    hapticOnClick = true,
                                    onClick = onOpenApkInspector
                                )
                                NoctuaSurfaceDivider(startIndent = 50.dp)
                                NoctuaListRow(
                                    title = tr("Modo Viaje / Frontera", "Travel / Border Mode"),
                                    subtitle = tr(
                                        "Checklist de endurecimiento antes de viajar o reparar.",
                                        "Hardening checklist before traveling or repairs."
                                    ),
                                    icon = Icons.Outlined.FlightTakeoff,
                                    iconTint = colors.accent,
                                    hapticOnClick = true,
                                    onClick = onOpenTravelMode
                                )
                            }
                        }
                    }

                    groupedBySection.forEachIndexed { groupIndex, (section, checks) ->
                        val earnedSectionPts = checks.sumOf { it.resolvedEarnedPoints }
                        val maxSectionPts = checks.sumOf { it.pointsWeight }
                        val allPassed = earnedSectionPts == maxSectionPts
                        val isExpanded = section.name !in collapsedSections

                        item(key = "section_${section.name}") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                NoctuaSectionHeader(
                                    title = tr(section.titleEs, section.titleEn),
                                    trailingLabel = if (isTactical) {
                                        "${checks.size} ${tr("controles", "checks")}"
                                    } else {
                                        "$earnedSectionPts/$maxSectionPts pts"
                                    },
                                    trailingColor = if (allPassed) colors.securityGreen else colors.textSecondary,
                                    collapsible = true,
                                    expanded = isExpanded,
                                    onHeaderClick = {
                                        collapsedSections = if (isExpanded) {
                                            collapsedSections + section.name
                                        } else {
                                            collapsedSections - section.name
                                        }
                                    }
                                )

                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = if (animationsEnabled) {
                                        expandVertically(animationSpec = NoctuaMotion.snappySpring()) +
                                            fadeIn(animationSpec = NoctuaMotion.snappySpring())
                                    } else {
                                        expandVertically(animationSpec = snap()) +
                                            fadeIn(animationSpec = snap())
                                    },
                                    exit = if (animationsEnabled) {
                                        shrinkVertically(animationSpec = NoctuaMotion.snappySpring()) +
                                            fadeOut(animationSpec = NoctuaMotion.snappySpring())
                                    } else {
                                        shrinkVertically(animationSpec = snap()) +
                                            fadeOut(animationSpec = snap())
                                    }
                                ) {
                                    Column {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        NoctuaGroupedSurface(
                                            modifier = if (groupIndex == 0) {
                                                Modifier.noctuaSpotlightTarget("spotlight_first_check")
                                            } else {
                                                Modifier
                                            }
                                        ) {
                                            checks.forEachIndexed { index, check ->
                                                SecurityCheckRow(
                                                    check = check,
                                                    onClick = { selectedCheckId = check.id }
                                                )
                                                if (index < checks.lastIndex) {
                                                    NoctuaSurfaceDivider(startIndent = 50.dp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
