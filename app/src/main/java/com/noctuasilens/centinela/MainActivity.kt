package com.noctuasilens.centinela

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.data.preferences.AppPreferences
import com.noctuasilens.centinela.ui.dashboard.DashboardViewModel
import com.noctuasilens.centinela.ui.navigation.CentinelaShell
import com.noctuasilens.centinela.ui.onboarding.OnboardingScreen
import com.noctuasilens.centinela.ui.splash.SplashScreen
import com.noctuasilens.centinela.ui.theme.CentinelaTheme

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()
    private lateinit var appPreferences: AppPreferences
    private var hasHandledInitialResume = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appPreferences = AppPreferences(applicationContext)
        enableEdgeToEdge()
        setContent {
            val userSettings by appPreferences.settings.collectAsState()
            val userProgress by dashboardViewModel.userProgress.collectAsState()
            val handleLanguageChange: (AppLanguage) -> Unit = { lang ->
                appPreferences.setLanguage(lang)
                dashboardViewModel.runAudit()
            }

            CompositionLocalProvider(LocalAppLanguage provides userSettings.language) {
                CentinelaTheme(
                    themeMode = userSettings.themeMode,
                    personality = userSettings.personality
                ) {
                    var showSplash by rememberSaveable {
                        mutableStateOf(
                            userSettings.showSplashOnLaunch &&
                                intent?.getStringExtra(CentinelaApp.EXTRA_SHORTCUT_ACTION) == null
                        )
                    }
                    var replayGuideActive by rememberSaveable { mutableStateOf(false) }
                    var pendingSpotlightTour by rememberSaveable { mutableStateOf(false) }
                    var pendingShortcutAction by rememberSaveable {
                        mutableStateOf(intent?.getStringExtra(CentinelaApp.EXTRA_SHORTCUT_ACTION))
                    }

                    val stage = when {
                        showSplash -> 0
                        !userSettings.hasCompletedOnboarding || replayGuideActive -> 1
                        else -> 2
                    }

                    Crossfade(
                        targetState = stage,
                        animationSpec = tween(durationMillis = 300),
                        label = "appStageCrossfade"
                    ) { currentStage ->
                        when (currentStage) {
                            0 -> SplashScreen(onTimeout = { showSplash = false })
                            1 -> OnboardingScreen(
                                onStartTour = {
                                    appPreferences.completeOnboarding()
                                    replayGuideActive = false
                                    pendingSpotlightTour = true
                                },
                                onSkip = {
                                    appPreferences.completeOnboarding()
                                    replayGuideActive = false
                                    pendingSpotlightTour = false
                                },
                                onLanguageChange = handleLanguageChange
                            )
                            else -> CentinelaShell(
                                dashboardViewModel = dashboardViewModel,
                                settings = userSettings,
                                progress = userProgress,
                                onThemeModeChange = appPreferences::setThemeMode,
                                onPersonalityChange = appPreferences::setPersonality,
                                onLanguageChange = handleLanguageChange,
                                onAutoAuditChange = appPreferences::setAutoAuditOnResume,
                                onShowSplashChange = appPreferences::setShowSplashOnLaunch,
                                onReplayGuide = { replayGuideActive = true },
                                onResetDefaults = appPreferences::resetDefaults,
                                startSpotlightTour = pendingSpotlightTour,
                                onSpotlightTourConsumed = { pendingSpotlightTour = false },
                                pendingShortcutAction = pendingShortcutAction,
                                onShortcutActionConsumed = { pendingShortcutAction = null }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!hasHandledInitialResume) {
            hasHandledInitialResume = true
            return
        }
        if (::appPreferences.isInitialized && appPreferences.settings.value.autoAuditOnResume) {
            dashboardViewModel.runAudit()
        }
    }
}
