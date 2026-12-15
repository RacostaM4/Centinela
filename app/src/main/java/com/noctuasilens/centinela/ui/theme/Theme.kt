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

@Immutable
data class CentinelaColors(
    val background: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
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
    accent = AccentCyanDark,
    onAccent = Color(0xFF06131F),
    accentSurface = AccentCyanSurfaceDark,
    emblemFill = Color(0xFF0B1928),
    emblemPrimaryStroke = AccentCyanDark,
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
    accent = AccentCyanLight,
    onAccent = Color.White,
    accentSurface = AccentCyanSurfaceLight,
    emblemFill = Color(0xFF0C2238),
    emblemPrimaryStroke = Color(0xFF38BDF8),
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    securityGreen = SecurityGreenDarkText,
    securityAmber = SecurityAmberDarkText,
    securityRed = SecurityRedDarkText,
    isDark = false
)

// Nivel 2: Negro OLED absoluto + Índigo eléctrico y texto lavanda claro
private val AmoledCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF05050B),
    surfaceCard = Color(0xFF0A0A14),
    surfaceElevated = Color(0xFF121224),
    surfaceBorder = Color(0xFF252347),
    accent = AccentAmoledIndigo,
    onAccent = Color(0xFF070714),
    accentSurface = AccentAmoledIndigoSurface,
    emblemFill = Color(0xFF0D0C22),
    emblemPrimaryStroke = AccentAmoledIndigo,
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB4BEFE),
    textMuted = Color(0xFF73799C)
)

// Nivel 3: Consola táctica + Verde fósforo y tipografía menta/salvia
private val TerminalCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF040A07),
    surface = Color(0xFF07120C),
    surfaceCard = Color(0xFF0C1C14),
    surfaceElevated = Color(0xFF12281D),
    surfaceBorder = Color(0xFF1E4230),
    accent = AccentTerminal,
    onAccent = Color(0xFF03170E),
    accentSurface = AccentTerminalSurface,
    emblemFill = Color(0xFF082015),
    emblemPrimaryStroke = AccentTerminal,
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFF88BFA4),
    textMuted = Color(0xFF7AA891)
)

// Nivel 4: Carbón cálido + Oro Noctua y tipografía marfil/bronce
private val NoctuaGoldCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF0C0A07),
    surface = Color(0xFF14100B),
    surfaceCard = Color(0xFF1C160F),
    surfaceElevated = Color(0xFF261E14),
    surfaceBorder = Color(0xFF423320),
    accent = AccentNoctuaGold,
    onAccent = Color(0xFF1A1204),
    accentSurface = AccentNoctuaGoldSurface,
    emblemFill = Color(0xFF21180B),
    emblemPrimaryStroke = AccentNoctuaGold,
    textPrimary = Color(0xFFFEFCE8),
    textSecondary = Color(0xFFD1C0A3),
    textMuted = Color(0xFFA89476)
)

// Nivel 5: Acero monocromo + Platino brillante
private val PlatinumCentinelaColors = DarkCentinelaColors.copy(
    background = Color(0xFF0B0C0F),
    surface = Color(0xFF12141A),
    surfaceCard = Color(0xFF181B22),
    surfaceElevated = Color(0xFF222630),
    surfaceBorder = Color(0xFF3A404F),
    accent = AccentPlatinum,
    onAccent = Color(0xFF0B0C0F),
    accentSurface = AccentPlatinumSurface,
    emblemFill = Color(0xFF161920),
    emblemPrimaryStroke = AccentPlatinum,
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB8C1D1),
    textMuted = Color(0xFF95A0B3)
)

val LocalCentinelaColors = staticCompositionLocalOf { DarkCentinelaColors }

object CentinelaThemeTokens {
    val colors: CentinelaColors
        @Composable
        get() = LocalCentinelaColors.current
}

@Composable
fun CentinelaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val centinelaColors = when (themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) DarkCentinelaColors else LightCentinelaColors
        ThemeMode.DARK -> DarkCentinelaColors
        ThemeMode.LIGHT -> LightCentinelaColors
        ThemeMode.AMOLED -> AmoledCentinelaColors
        ThemeMode.TERMINAL -> TerminalCentinelaColors
        ThemeMode.NOCTUA_GOLD -> NoctuaGoldCentinelaColors
        ThemeMode.PLATINUM -> PlatinumCentinelaColors
    }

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
            } else {
                val controller = WindowCompat.getInsetsController(activity.window, view)
                controller.isAppearanceLightStatusBars = !centinelaColors.isDark
                controller.isAppearanceLightNavigationBars = !centinelaColors.isDark
            }
        }
    }

    CompositionLocalProvider(LocalCentinelaColors provides centinelaColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = Typography,
            content = content
        )
    }
}
