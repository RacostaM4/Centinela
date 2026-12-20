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
                CentinelaTheme(themeMode = userSettings.themeMode) {
                    var showSplash by rememberSaveable {
                        mutableStateOf(userSettings.showSplashOnLaunch)
                    }

                    val stage = when {
                        showSplash -> 0
                        !userSettings.hasCompletedOnboarding -> 1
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
                                onFinish = appPreferences::completeOnboarding,
                                onLanguageChange = handleLanguageChange
                            )
                            else -> CentinelaShell(
                                dashboardViewModel = dashboardViewModel,
                                settings = userSettings,
                                progress = userProgress,
                                onThemeModeChange = appPreferences::setThemeMode,
                                onLanguageChange = handleLanguageChange,
                                onAutoAuditChange = appPreferences::setAutoAuditOnResume,
                                onShowSplashChange = appPreferences::setShowSplashOnLaunch,
                                onResetDefaults = appPreferences::resetDefaults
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
