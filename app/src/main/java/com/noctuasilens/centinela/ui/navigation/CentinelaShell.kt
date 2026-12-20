package com.noctuasilens.centinela.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.centinela.data.preferences.UserProgress
import com.noctuasilens.centinela.data.preferences.UserSettings
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.dashboard.DashboardScreen
import com.noctuasilens.centinela.ui.dashboard.DashboardUiState
import com.noctuasilens.centinela.ui.dashboard.DashboardViewModel
import com.noctuasilens.centinela.ui.guide.GuideScreen
import com.noctuasilens.centinela.ui.ranks.RanksScreen
import com.noctuasilens.centinela.ui.settings.SettingsScreen
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

private enum class CentinelaTab(
    val labelEs: String,
    val labelEn: String,
    val icon: ImageVector
) {
    AUDIT("Auditoría", "Audit", Icons.Outlined.Shield),
    RANKS("Rangos", "Ranks", Icons.Outlined.MilitaryTech),
    GUIDE("Sabiduría", "Wisdom", Icons.Outlined.MenuBook)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CentinelaShell(
    dashboardViewModel: DashboardViewModel,
    settings: UserSettings,
    progress: UserProgress,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoAuditChange: (Boolean) -> Unit,
    onShowSplashChange: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    var selectedTab by rememberSaveable { mutableStateOf(CentinelaTab.AUDIT) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val uiState by dashboardViewModel.uiState.collectAsState()

    BackHandler(enabled = showSettings) {
        showSettings = false
    }

    val currentReport = (uiState as? DashboardUiState.Success)?.report
    val currentRank = currentReport?.rank ?: UserRank.POLLUELO
    val liveCompletedLevel = currentReport?.let { AuditEngine.resolveCompletedRankLevel(it.checks) } ?: 0
    val effectiveCompletedLevel = maxOf(liveCompletedLevel, progress.highestCompletedRankLevel)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        if (showSettings) {
                            IconButton(onClick = { showSettings = false }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = tr("Volver", "Back"),
                                    tint = colors.textPrimary
                                )
                            }
                        }
                    },
                    title = {
                        if (showSettings) {
                            Text(
                                text = tr("Configuración", "Settings"),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Centinela",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = tr("Auditoría local · On-device", "Local audit · On-device"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (!showSettings) {
                            if (selectedTab == CentinelaTab.AUDIT) {
                                IconButton(onClick = { dashboardViewModel.runAudit() }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = tr("Volver a auditar", "Re-run audit"),
                                        tint = colors.accent
                                    )
                                }
                            }
                            IconButton(onClick = { showSettings = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = tr("Configuración", "Settings"),
                                    tint = colors.textSecondary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.surface
                    )
                )
                HorizontalDivider(color = colors.surfaceBorder, thickness = 1.dp)
            }
        },
        bottomBar = {
            if (!showSettings) {
                Column {
                    HorizontalDivider(color = colors.surfaceBorder, thickness = 1.dp)
                    NavigationBar(
                        containerColor = colors.surface,
                        tonalElevation = 0.dp
                    ) {
                        CentinelaTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val tabLabel = tr(tab.labelEs, tab.labelEn)
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tabLabel,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.accent,
                                    selectedTextColor = colors.accent,
                                    indicatorColor = colors.accentSurface,
                                    unselectedIconColor = colors.textMuted,
                                    unselectedTextColor = colors.textMuted
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showSettings) {
                SettingsScreen(
                    settings = settings,
                    unlockedRankLevel = effectiveCompletedLevel,
                    onThemeModeChange = onThemeModeChange,
                    onLanguageChange = onLanguageChange,
                    onAutoAuditChange = onAutoAuditChange,
                    onShowSplashChange = onShowSplashChange,
                    onResetDefaults = onResetDefaults
                )
            } else {
                when (selectedTab) {
                    CentinelaTab.AUDIT -> DashboardScreen(
                        uiState = uiState,
                        onRemedyClick = { context, action ->
                            dashboardViewModel.executeRemedy(context, action)
                        }
                    )
                    CentinelaTab.RANKS -> RanksScreen(
                        currentRank = currentRank,
                        report = currentReport,
                        progress = progress,
                        activeThemeMode = settings.themeMode,
                        onApplyTheme = onThemeModeChange
                    )
                    CentinelaTab.GUIDE -> GuideScreen()
                }
            }
        }
    }
}
