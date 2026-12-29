package com.noctuasilens.centinela.data.preferences

import android.content.Context
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.widget.CentinelaPostureWidget
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(
    val label: String,
    val requiredRankLevel: Int = 0
) {
    SYSTEM("Sistema", 0),
    DARK("Oscuro", 0),
    LIGHT("Claro", 0),
    AMOLED("AMOLED Índigo", 2),
    TERMINAL("Terminal Fósforo", 3),
    NOCTUA_GOLD("Noctua Gold", 4),
    PLATINUM("Platino Élite", 5);

    val isProTheme: Boolean
        get() = requiredRankLevel > 0

    fun localizedLabel(lang: AppLanguage = AppLocale.current): String = when (this) {
        SYSTEM -> trSync("Sistema", "System", lang)
        DARK -> trSync("Oscuro", "Dark", lang)
        LIGHT -> trSync("Claro", "Light", lang)
        AMOLED -> trSync("AMOLED Índigo", "AMOLED Indigo", lang)
        TERMINAL -> trSync("Terminal Fósforo", "Phosphor Terminal", lang)
        NOCTUA_GOLD -> trSync("Noctua Gold", "Noctua Gold", lang)
        PLATINUM -> trSync("Platino Élite", "Elite Platinum", lang)
    }
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val personality: NoctuaPersonality = NoctuaPersonality.CLASSIC,
    val autoAuditOnResume: Boolean = true,
    val showSplashOnLaunch: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val language: AppLanguage = AppLanguage.systemDefault()
)

data class UserProgress(
    val highestCompletedRankLevel: Int = 0,
    val bestSecurityScore: Int = 0,
    val lastAuditTimestamp: Long = 0L,
    val auditDaysCount: Int = 0
)

class AppPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _progress = MutableStateFlow(readProgress())
    val progress: StateFlow<UserProgress> = _progress.asStateFlow()

    private fun readSettings(): UserSettings {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.name)
        val themeMode = ThemeMode.entries.find { it.name == themeName } ?: ThemeMode.DARK
        val personality = NoctuaPersonality.fromStorageValue(
            prefs.getString(KEY_PERSONALITY, NoctuaPersonality.CLASSIC.name)
        )
        val language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))
            ?: AppLanguage.systemDefault()
        AppLocale.current = language
        return UserSettings(
            themeMode = themeMode,
            personality = personality,
            autoAuditOnResume = prefs.getBoolean(KEY_AUTO_AUDIT_ON_RESUME, true),
            showSplashOnLaunch = prefs.getBoolean(KEY_SHOW_SPLASH, true),
            hasCompletedOnboarding = prefs.getBoolean(KEY_ONBOARDING_DONE, false),
            language = language
        )
    }

    private fun readProgress(): UserProgress {
        val days = prefs.getStringSet(KEY_AUDIT_DAYS, emptySet()) ?: emptySet()
        return UserProgress(
            highestCompletedRankLevel = prefs.getInt(KEY_HIGHEST_COMPLETED_RANK, 0),
            bestSecurityScore = prefs.getInt(KEY_BEST_SCORE, 0),
            lastAuditTimestamp = prefs.getLong(KEY_LAST_AUDIT, 0L),
            auditDaysCount = days.size
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setPersonality(personality: NoctuaPersonality) {
        prefs.edit().putString(KEY_PERSONALITY, personality.name).apply()
        _settings.value = _settings.value.copy(personality = personality)
    }

    fun setAutoAuditOnResume(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_AUDIT_ON_RESUME, enabled).apply()
        _settings.value = _settings.value.copy(autoAuditOnResume = enabled)
    }

    fun setShowSplashOnLaunch(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SPLASH, enabled).apply()
        _settings.value = _settings.value.copy(showSplashOnLaunch = enabled)
    }

    fun setLanguage(language: AppLanguage) {
        AppLocale.current = language
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _settings.value = _settings.value.copy(language = language)
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
        _settings.value = _settings.value.copy(hasCompletedOnboarding = true)
    }

    fun recordAuditResult(completedRankLevel: Int, securityScore: Int, timestamp: Long) {
        val current = _progress.value
        val newHighestCompleted = maxOf(current.highestCompletedRankLevel, completedRankLevel)
        val newBest = maxOf(current.bestSecurityScore, securityScore)
        val todayKey = java.time.LocalDate.now().toString()
        val updatedDays = (prefs.getStringSet(KEY_AUDIT_DAYS, emptySet()) ?: emptySet()) + todayKey

        prefs.edit()
            .putInt(KEY_HIGHEST_COMPLETED_RANK, newHighestCompleted)
            .putInt(KEY_LATEST_RANK_LEVEL, completedRankLevel)
            .putInt(KEY_LATEST_SCORE, securityScore)
            .putInt(KEY_BEST_SCORE, newBest)
            .putLong(KEY_LAST_AUDIT, timestamp)
            .putStringSet(KEY_AUDIT_DAYS, updatedDays)
            .apply()

        CentinelaPostureWidget.updateAllWidgets(appContext)

        // Si tenía activo un tema Pro de un nivel aún no completado al 100%, regresa a DARK
        val activeTheme = _settings.value.themeMode
        if (activeTheme.requiredRankLevel > newHighestCompleted) {
            setThemeMode(ThemeMode.DARK)
        }

        _progress.value = UserProgress(
            highestCompletedRankLevel = newHighestCompleted,
            bestSecurityScore = newBest,
            lastAuditTimestamp = timestamp,
            auditDaysCount = updatedDays.size
        )
    }

    fun resetDefaults() {
        prefs.edit()
            .remove(KEY_THEME_MODE)
            .remove(KEY_PERSONALITY)
            .remove(KEY_AUTO_AUDIT_ON_RESUME)
            .remove(KEY_SHOW_SPLASH)
            .apply()
        _settings.value = UserSettings(
            hasCompletedOnboarding = _settings.value.hasCompletedOnboarding,
            language = _settings.value.language
        )
    }

    private companion object {
        const val PREFS_NAME = "centinela_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_PERSONALITY = "ui_personality"
        const val KEY_AUTO_AUDIT_ON_RESUME = "auto_audit_on_resume"
        const val KEY_SHOW_SPLASH = "show_splash"
        const val KEY_ONBOARDING_DONE = "onboarding_done"
        const val KEY_LANGUAGE = "app_language"
        const val KEY_HIGHEST_COMPLETED_RANK = "highest_completed_rank_v2"
        const val KEY_LATEST_RANK_LEVEL = "latest_rank_level"
        const val KEY_LATEST_SCORE = "latest_security_score"
        const val KEY_BEST_SCORE = "best_security_score"
        const val KEY_LAST_AUDIT = "last_audit_timestamp"
        const val KEY_AUDIT_DAYS = "audit_days_set"
    }
}
