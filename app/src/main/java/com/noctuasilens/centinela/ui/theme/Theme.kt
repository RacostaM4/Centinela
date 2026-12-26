package com.noctuasilens.centinela.ui.theme

import android.app.Activity
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.core.design.NoctuaColors
import com.noctuasilens.core.design.NoctuaTheme
import com.noctuasilens.core.design.NoctuaThemeMode
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaPalette
import com.noctuasilens.core.design.designsystem.NoctuaPersonality

@Immutable
data class CentinelaColors(
    val background: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val subtleDivider: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSurface: Color,
    val emblemFill: Color,
    val emblemPrimaryStroke: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val securityGreen: Color,
    val securityAmber: Color,
    val securityRed: Color,
    val isDark: Boolean
)

private val DarkCentinelaColors = CentinelaColors(
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceCard = SurfaceCardDark,
    surfaceElevated = SurfaceElevatedDark,
    surfaceBorder = SurfaceBorderDark,
    subtleDivider = SubtleDividerDark,
    accent = AccentEmeraldDark,
    onAccent = Color(0xFF041510),
    accentSurface = AccentEmeraldSurfaceDark,
    emblemFill = Color(0xFF0D1B16),
    emblemPrimaryStroke = AccentEmeraldDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    securityGreen = SecurityGreen,
    securityAmber = SecurityAmber,
    securityRed = SecurityRed,
    isDark = true
)

private val LightCentinelaColors = CentinelaColors(
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceCard = SurfaceCardLight,
    surfaceElevated = SurfaceElevatedLight,
    surfaceBorder = SurfaceBorderLight,
    subtleDivider = SubtleDividerLight,
    accent = AccentEmeraldLight,
    onAccent = Color.White,
    accentSurface = AccentEmeraldSurfaceLight,
    emblemFill = Color(0xFF0D1B16),
    emblemPrimaryStroke = AccentEmeraldDark,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    securityGreen = SecurityGreenDarkText,
    securityAmber = SecurityAmberDarkText,
    securityRed = SecurityRedDarkText,
    isDark = false
)

// Nivel 2: Negro OLED absoluto + Índigo sobrio
private val AmoledCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceCard = Color(0xFF0B0D14),
    surfaceElevated = Color(0xFF141824),
    surfaceBorder = Color(0x14FFFFFF),
    subtleDivider = Color(0x10FFFFFF),
    accent = AccentAmoledIndigo,
    onAccent = Color(0xFF070714),
    accentSurface = AccentAmoledIndigoSurface,
    emblemFill = Color(0xFF0D0C22),
    emblemPrimaryStroke = AccentAmoledIndigo,
    textPrimary = Color(0xFFF5F7FF),
    textSecondary = Color(0xFF9EA8C7),
    textMuted = Color(0xFF6B7390)
)

// Nivel 3: Consola táctica + Verde fósforo contenido
private val TerminalCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF050A08),
    surface = Color(0xFF050A08),
    surfaceCard = Color(0xFF0C1612),
    surfaceElevated = Color(0xFF13221C),
    surfaceBorder = Color(0x14FFFFFF),
    subtleDivider = Color(0x10FFFFFF),
    accent = AccentTerminal,
    onAccent = Color(0xFF03170E),
    accentSurface = AccentTerminalSurface,
    emblemFill = Color(0xFF082015),
    emblemPrimaryStroke = AccentTerminal,
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFF8FB5A4),
    textMuted = Color(0xFF5F8373)
)

// Nivel 4: Carbón cálido + Oro Noctua discreto
private val NoctuaGoldCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF0B0A08),
    surface = Color(0xFF0B0A08),
    surfaceCard = Color(0xFF15120E),
    surfaceElevated = Color(0xFF1E1A14),
    surfaceBorder = Color(0x14FFFFFF),
    subtleDivider = Color(0x10FFFFFF),
    accent = AccentNoctuaGold,
    onAccent = Color(0xFF1A1204),
    accentSurface = AccentNoctuaGoldSurface,
    emblemFill = Color(0xFF21180B),
    emblemPrimaryStroke = AccentNoctuaGold,
    textPrimary = Color(0xFFFAF6EE),
    textSecondary = Color(0xFFBBAE97),
    textMuted = Color(0xFF847864)
)

// Nivel 5: Acero monocromo + Platino sobrio
private val PlatinumCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF0A0B0E),
    surface = Color(0xFF0A0B0E),
    surfaceCard = Color(0xFF12141A),
    surfaceElevated = Color(0xFF1A1D25),
    surfaceBorder = Color(0x14FFFFFF),
    subtleDivider = Color(0x10FFFFFF),
    accent = AccentPlatinum,
    onAccent = Color(0xFF0A0B0E),
    accentSurface = AccentPlatinumSurface,
    emblemFill = Color(0xFF161920),
    emblemPrimaryStroke = AccentPlatinum,
    textPrimary = Color(0xFFF6F7FA),
    textSecondary = Color(0xFFA7B0BE),
    textMuted = Color(0xFF707887)
)

val LocalCentinelaColors = staticCompositionLocalOf { DarkCentinelaColors }

object CentinelaThemeTokens {
    val colors: CentinelaColors
        @Composable
        get() = LocalCentinelaColors.current
}

private fun CentinelaColors.toNoctuaColors(): NoctuaColors = NoctuaColors(
    isDark = isDark,
    background = background,
    surface = surfaceCard,
    surfaceElevated = surfaceElevated,
    border = surfaceBorder,
    primary = accent,
    onPrimary = onAccent,
    secondary = accent,
    textPrimary = textPrimary,
    textSecondary = textSecondary,
    textMuted = textMuted,
    success = securityGreen,
    warning = securityAmber,
    danger = securityRed,
    subtleDivider = subtleDivider,
    primarySubtle = accentSurface
)

private fun CentinelaColors.adaptForPersonality(personality: NoctuaPersonality): CentinelaColors = when (personality) {
    NoctuaPersonality.CLASSIC -> this
    NoctuaPersonality.MANGA -> if (isDark) {
        val isBaseDark = background == BackgroundDark
        copy(
            background = if (isBaseDark) NoctuaPalette.InkPaperDark else background,
            surface = if (isBaseDark) NoctuaPalette.InkPaperDark else surface,
            surfaceCard = if (isBaseDark) NoctuaPalette.MangaPanelDark else surfaceCard,
            surfaceElevated = if (isBaseDark) NoctuaPalette.MangaElevatedDark else surfaceElevated,
            surfaceBorder = NoctuaPalette.MangaInkStrokeDark,
            subtleDivider = NoctuaPalette.MangaDividerDark
        )
    } else {
        copy(
            background = NoctuaPalette.InkPaperLight,
            surface = NoctuaPalette.InkPaperLight,
            surfaceCard = NoctuaPalette.MangaPanelLight,
            surfaceElevated = NoctuaPalette.MangaElevatedLight,
            surfaceBorder = NoctuaPalette.MangaInkStrokeLight,
            subtleDivider = NoctuaPalette.MangaDividerLight,
            textPrimary = NoctuaPalette.InkWarmPrimary,
            textSecondary = NoctuaPalette.InkWarmSecondary,
            textMuted = NoctuaPalette.InkWarmMuted
        )
    }
    NoctuaPersonality.TACTICAL -> if (isDark) {
        val isBaseDark = background == BackgroundDark
        copy(
            background = if (isBaseDark) NoctuaPalette.TacticalBaseDark else background,
            surface = if (isBaseDark) NoctuaPalette.TacticalBaseDark else surface,
            surfaceCard = if (isBaseDark) NoctuaPalette.TacticalSurfaceDark else surfaceCard,
            surfaceElevated = if (isBaseDark) NoctuaPalette.TacticalElevatedDark else surfaceElevated,
            surfaceBorder = accent.copy(alpha = 0.26f),
            subtleDivider = NoctuaPalette.TacticalDividerDark,
            textPrimary = if (isBaseDark) NoctuaPalette.TacticalInkPrimary else textPrimary,
            textSecondary = if (isBaseDark) NoctuaPalette.TacticalInkSecondary else textSecondary,
            textMuted = if (isBaseDark) NoctuaPalette.TacticalInkMuted else textMuted
        )
    } else {
        copy(
            background = NoctuaPalette.TacticalBaseLight,
            surface = NoctuaPalette.TacticalBaseLight,
            surfaceCard = NoctuaPalette.TacticalSurfaceLight,
            surfaceElevated = NoctuaPalette.TacticalElevatedLight,
            surfaceBorder = accent.copy(alpha = 0.28f),
            subtleDivider = NoctuaPalette.TacticalDividerLight
        )
    }
}

@Composable
fun CentinelaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    personality: NoctuaPersonality = NoctuaPersonality.CLASSIC,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val baseCentinelaColors = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) DarkCentinelaColors else LightCentinelaColors
        ThemeMode.DARK -> DarkCentinelaColors
        ThemeMode.LIGHT -> LightCentinelaColors
        ThemeMode.AMOLED -> AmoledCentinelaColors
        ThemeMode.TERMINAL -> TerminalCentinelaColors
        ThemeMode.NOCTUA_GOLD -> NoctuaGoldCentinelaColors
        ThemeMode.PLATINUM -> PlatinumCentinelaColors
    }
    val centinelaColors = baseCentinelaColors.adaptForPersonality(personality)

    val materialScheme = if (centinelaColors.isDark) {
        darkColorScheme(
            primary = centinelaColors.accent,
            onPrimary = centinelaColors.onAccent,
            primaryContainer = centinelaColors.accentSurface,
            onPrimaryContainer = centinelaColors.accent,
            secondary = centinelaColors.securityGreen,
            onSecondary = centinelaColors.background,
            background = centinelaColors.background,
            onBackground = centinelaColors.textPrimary,
            surface = centinelaColors.surface,
            onSurface = centinelaColors.textPrimary,
            surfaceVariant = centinelaColors.surfaceCard,
            onSurfaceVariant = centinelaColors.textSecondary,
            outline = centinelaColors.surfaceBorder
        )
    } else {
        lightColorScheme(
            primary = centinelaColors.accent,
            onPrimary = centinelaColors.onAccent,
            primaryContainer = centinelaColors.accentSurface,
            onPrimaryContainer = centinelaColors.accent,
            secondary = centinelaColors.securityGreen,
            onSecondary = Color.White,
            background = centinelaColors.background,
            onBackground = centinelaColors.textPrimary,
            surface = centinelaColors.surface,
            onSurface = centinelaColors.textPrimary,
            surfaceVariant = centinelaColors.surfaceCard,
            onSurfaceVariant = centinelaColors.textSecondary,
            outline = centinelaColors.surfaceBorder
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            if (activity is ComponentActivity) {
                val barStyle = if (centinelaColors.isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                activity.enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !centinelaColors.isDark
            controller.isAppearanceLightNavigationBars = !centinelaColors.isDark
        }
    }

    val baseNoctuaMode = if (centinelaColors.isDark) NoctuaThemeMode.DARK else NoctuaThemeMode.LIGHT
    CompositionLocalProvider(LocalCentinelaColors provides centinelaColors) {
        NoctuaTheme(
            mode = baseNoctuaMode,
            personality = personality,
            applySystemBars = false,
            colorsOverride = centinelaColors.toNoctuaColors()
        ) {
            MaterialTheme(
                colorScheme = materialScheme,
                typography = NoctuaThemeTokens.typography.materialTypography,
                content = content
            )
        }
    }
}
