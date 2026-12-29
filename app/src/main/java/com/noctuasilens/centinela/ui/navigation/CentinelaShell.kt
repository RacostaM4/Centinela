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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.core.design.branding.NoctuaAppBrand
import com.noctuasilens.core.design.designsystem.NoctuaAboutConfig
import com.noctuasilens.core.design.designsystem.NoctuaAboutScreen
import com.noctuasilens.core.design.designsystem.NoctuaFaqItem
import com.noctuasilens.centinela.core.security.AuditEngine
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.centinela.data.preferences.UserProgress
import com.noctuasilens.centinela.data.preferences.UserSettings
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.dashboard.DashboardScreen
import com.noctuasilens.centinela.ui.dashboard.DashboardUiState
import com.noctuasilens.centinela.ui.dashboard.DashboardViewModel
import com.noctuasilens.centinela.CentinelaApp
import com.noctuasilens.centinela.ui.guide.GuideScreen
import com.noctuasilens.centinela.ui.ranks.RanksScreen
import com.noctuasilens.centinela.ui.settings.SettingsScreen
import com.noctuasilens.centinela.ui.tools.ApkInspectorSheet
import com.noctuasilens.centinela.ui.tools.TravelModeSheet
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.LocalNoctuaSpotlightController
import com.noctuasilens.core.design.designsystem.NoctuaHalftoneBackground
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.NoctuaSpotlightOverlay
import com.noctuasilens.core.design.designsystem.NoctuaSpotlightStep
import com.noctuasilens.core.design.designsystem.noctuaSpotlightTarget
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics
import com.noctuasilens.core.design.designsystem.rememberNoctuaSpotlightController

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
    onPersonalityChange: (NoctuaPersonality) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoAuditChange: (Boolean) -> Unit,
    onShowSplashChange: (Boolean) -> Unit,
    onReplayGuide: () -> Unit = {},
    onResetDefaults: () -> Unit,
    startSpotlightTour: Boolean = false,
    onSpotlightTourConsumed: () -> Unit = {},
    pendingShortcutAction: String? = null,
    onShortcutActionConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val haptics = rememberNoctuaHaptics()
    val spotlightController = rememberNoctuaSpotlightController()
    val dashboardListState = rememberLazyListState()
    var selectedTab by rememberSaveable { mutableStateOf(CentinelaTab.AUDIT) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var showApkInspector by rememberSaveable { mutableStateOf(false) }
    var showTravelMode by rememberSaveable { mutableStateOf(false) }
    val uiState by dashboardViewModel.uiState.collectAsState()
    val isEnglish = LocalAppLanguage.current == AppLanguage.ENGLISH

    LaunchedEffect(pendingShortcutAction) {
        when (pendingShortcutAction) {
            CentinelaApp.ACTION_TRAVEL_MODE -> {
                selectedTab = CentinelaTab.AUDIT
                showSettings = false
                showAbout = false
                showTravelMode = true
                onShortcutActionConsumed()
            }
            CentinelaApp.ACTION_AUDIT -> {
                selectedTab = CentinelaTab.AUDIT
                showSettings = false
                showAbout = false
                dashboardViewModel.runAudit()
                onShortcutActionConsumed()
            }
        }
    }

    BackHandler(enabled = spotlightController.isActive) {
        spotlightController.dismiss()
    }
    BackHandler(enabled = showAbout && !spotlightController.isActive) {
        showAbout = false
    }
    BackHandler(enabled = showSettings && !showAbout && !spotlightController.isActive) {
        showSettings = false
    }

    val currentReport = (uiState as? DashboardUiState.Success)?.report
    val currentRank = currentReport?.rank ?: UserRank.POLLUELO
    val liveCompletedLevel = currentReport?.let { AuditEngine.resolveCompletedRankLevel(it.checks) } ?: 0
    val effectiveCompletedLevel = maxOf(liveCompletedLevel, progress.highestCompletedRankLevel)

    var previousPosture by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    LaunchedEffect(currentReport?.timestamp, effectiveCompletedLevel) {
        val report = currentReport ?: return@LaunchedEffect
        val current = Triple(report.earnedPoints, report.passedChecks, effectiveCompletedLevel)
        val prev = previousPosture
        if (prev != null && (
                current.first > prev.first ||
                    current.second > prev.second ||
                    current.third > prev.third
                )
        ) {
            haptics.securityConfirm()
        }
        previousPosture = current
    }

    val isAuditReady = uiState is DashboardUiState.Success
    LaunchedEffect(startSpotlightTour, isAuditReady) {
        if (startSpotlightTour && isAuditReady) {
            selectedTab = CentinelaTab.AUDIT
            showSettings = false
            dashboardListState.scrollToItem(0)
            spotlightController.start()
            onSpotlightTourConsumed()
        }
    }

    val spotlightSteps = listOf(
        NoctuaSpotlightStep(
            targetId = "spotlight_posture",
            title = tr("Postura de Seguridad", "Security Posture"),
            description = tr(
                "Tu calificación ponderada en tiempo real. Toca el ícono (i) para ver cómo se calcula.",
                "Your live weighted security score. Tap the (i) icon to see how it is calculated."
            )
        ),
        NoctuaSpotlightStep(
            targetId = "spotlight_filters",
            title = tr("Filtros rápidos", "Quick filters"),
            description = tr(
                "Alterna entre Todos, Pendientes y Protegidos para enfocarte en lo que falta mejorar.",
                "Switch between All, Pending, and Protected to focus on what still needs attention."
            )
        ),
        NoctuaSpotlightStep(
            targetId = "spotlight_first_check",
            title = tr("Controles de seguridad", "Security checks"),
            description = tr(
                "Toca cualquier fila para ver por qué importa y cómo corregir el ajuste paso a paso.",
                "Tap any row to see why it matters and how to fix the setting step by step."
            )
        ),
        NoctuaSpotlightStep(
            targetId = "spotlight_tab_ranks",
            title = tr("Pestaña Rangos", "Ranks tab"),
            description = tr(
                "Sigue tu evolución, consulta acciones prioritarias y desbloquea temas exclusivos.",
                "Track your progression, review priority actions, and unlock exclusive themes."
            ),
            cornerRadius = 12.dp
        ),
        NoctuaSpotlightStep(
            targetId = "spotlight_tab_guide",
            title = tr("Pestaña Sabiduría", "Wisdom tab"),
            description = tr(
                "Explora 13 videoguías 100% offline con narración para prevenir fraudes y ataques reales.",
                "Watch 13 offline narrated video guides to prevent real-world scams and attacks."
            ),
            cornerRadius = 12.dp
        ),
        NoctuaSpotlightStep(
            targetId = "spotlight_settings",
            title = tr("Ajustes", "Settings"),
            description = tr(
                "Cambia idioma ES/EN, Personalidad (Clásica / Manga / Táctico) y temas visuales.",
                "Switch ES/EN language, Personality (Classic / Manga / Tactical), and visual themes."
            ),
            cornerRadius = 12.dp
        )
    )

    val dividerThickness = NoctuaThemeTokens.surfaceStyle.dividerThickness

    if (showAbout) {
        val aboutConfig = remember {
            NoctuaAboutConfig(
                brand = NoctuaAppBrand.CENTINELA,
                appName = "Centinela",
                versionName = "0.4.0-beta",
                versionCode = 7,
                securityBadgeEs = "Nivel 1 · 100% On-Device · 0 permisos de red",
                securityBadgeEn = "Level 1 · 100% On-Device · 0 network permissions",
                supportEmail = "soporte-centinela@noctuasecurity.org",
                privacyPolicyUrl = "https://racostam4.github.io/Centinela/privacy.html",
                repositoryUrl = "https://github.com/RacostaM4/Centinela",
                faqsEs = listOf(
                    NoctuaFaqItem(
                        "¿Por qué Centinela no usa Internet?",
                        "Centinela no declara el permiso android.permission.INTERNET en su manifiesto. Así el sistema operativo garantiza que ningún resultado de auditoría ni dato salga de tu dispositivo."
                    ),
                    NoctuaFaqItem(
                        "¿Cómo se calcula mi puntuación de seguridad?",
                        "Se ponderan 22 controles reales en 5 áreas según su impacto real en tu seguridad (bloqueo, cifrado, Keystore hardware, firma de compilación, DNS privado y más). Toca (i) en Auditoría para más detalles."
                    ),
                    NoctuaFaqItem(
                        "¿Para qué se usa QUERY_ALL_PACKAGES?",
                        "Exclusivamente de forma local para detectar apps autenticadoras 2FA, navegadores/VPN privados y permisos anómalos de otras apps instaladas. Jamás se envía a ningún servidor."
                    ),
                    NoctuaFaqItem(
                        "¿Cómo funcionan las 13 videoguías offline?",
                        "Todos los videos explicativos y su narración están empaquetados dentro de la app para que puedas verlos en cualquier momento sin conexión ni streaming."
                    )
                ),
                faqsEn = listOf(
                    NoctuaFaqItem(
                        "Why doesn't Centinela use the Internet?",
                        "Centinela does not declare android.permission.INTERNET in its manifest. Android itself guarantees no audit result or device data can ever leave your phone."
                    ),
                    NoctuaFaqItem(
                        "How is my security score calculated?",
                        "22 real checks across 5 areas are weighted by real-world impact (screen lock, encryption, hardware Keystore, build signature, private DNS, and more). Tap (i) in Audit for details."
                    ),
                    NoctuaFaqItem(
                        "Why is QUERY_ALL_PACKAGES used?",
                        "Strictly on-device to detect 2FA authenticators, privacy browsers/VPNs, and anomalous permissions on installed apps. Nothing ever leaves your phone."
                    ),
                    NoctuaFaqItem(
                        "How do the 13 offline video guides work?",
                        "All video guides and narration are bundled directly inside the app so you can watch them anytime without network access or streaming."
                    )
                )
            )
        }
        NoctuaAboutScreen(
            config = aboutConfig,
            isEnglish = isEnglish,
            onBack = { showAbout = false },
            onReplayGuide = {
                showAbout = false
                showSettings = false
                onReplayGuide()
            },
            modifier = modifier
        )
        return
    }

    CompositionLocalProvider(LocalNoctuaSpotlightController provides spotlightController) {
        NoctuaHalftoneBackground(modifier = modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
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
                                                text = tr("Auditoría local", "Local audit"),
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
                                        IconButton(
                                            onClick = {
                                                haptics.subtlePress()
                                                dashboardViewModel.runAudit()
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = tr("Volver a auditar", "Re-run audit"),
                                                tint = colors.accent
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { showSettings = true },
                                        modifier = Modifier.noctuaSpotlightTarget("spotlight_settings")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Settings,
                                            contentDescription = tr("Configuración", "Settings"),
                                            tint = colors.textSecondary
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent
                            )
                        )
                        HorizontalDivider(color = colors.subtleDivider, thickness = dividerThickness)
                    }
                },
                bottomBar = {
                    if (!showSettings) {
                        Column {
                            HorizontalDivider(color = colors.subtleDivider, thickness = dividerThickness)
                            NavigationBar(
                                containerColor = colors.background.copy(alpha = 0.94f),
                                tonalElevation = 0.dp
                            ) {
                                CentinelaTab.entries.forEach { tab ->
                                    val isSelected = selectedTab == tab
                                    val tabLabel = tr(tab.labelEs, tab.labelEn)
                                    val spotlightModifier = when (tab) {
                                        CentinelaTab.RANKS -> Modifier.noctuaSpotlightTarget("spotlight_tab_ranks")
                                        CentinelaTab.GUIDE -> Modifier.noctuaSpotlightTarget("spotlight_tab_guide")
                                        CentinelaTab.AUDIT -> Modifier
                                    }
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { selectedTab = tab },
                                        modifier = spotlightModifier,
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
                            onPersonalityChange = onPersonalityChange,
                            onLanguageChange = onLanguageChange,
                            onAutoAuditChange = onAutoAuditChange,
                            onShowSplashChange = onShowSplashChange,
                            onReplayGuide = {
                                showSettings = false
                                onReplayGuide()
                            },
                            onOpenAbout = { showAbout = true },
                            onResetDefaults = onResetDefaults
                        )
                    } else {
                        when (selectedTab) {
                            CentinelaTab.AUDIT -> DashboardScreen(
                                uiState = uiState,
                                listState = dashboardListState,
                                onOpenApkInspector = { showApkInspector = true },
                                onOpenTravelMode = { showTravelMode = true },
                                onRemedyClick = { context, action ->
                                    dashboardViewModel.executeRemedy(context, action)
                                }
                            )
                            CentinelaTab.RANKS -> RanksScreen(
                                currentRank = currentRank,
                                report = currentReport,
                                progress = progress,
                                activeThemeMode = settings.themeMode,
                                onApplyTheme = onThemeModeChange,
                                onRemedyClick = { context, action ->
                                    dashboardViewModel.executeRemedy(context, action)
                                }
                            )
                            CentinelaTab.GUIDE -> GuideScreen()
                        }
                    }
                }
            }

            NoctuaSpotlightOverlay(
                controller = spotlightController,
                steps = spotlightSteps,
                skipLabel = tr("Omitir", "Skip"),
                backLabel = tr("Atrás", "Back"),
                nextLabel = tr("Siguiente", "Next"),
                finishLabel = tr("¡Comenzar!", "Let's go!")
            )

            if (showApkInspector) {
                ApkInspectorSheet(onDismiss = { showApkInspector = false })
            }

            if (showTravelMode) {
                TravelModeSheet(onDismiss = { showTravelMode = false })
            }
        }
    }
}
