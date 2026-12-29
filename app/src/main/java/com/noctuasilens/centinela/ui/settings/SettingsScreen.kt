package com.noctuasilens.centinela.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.data.preferences.ThemeMode
import com.noctuasilens.centinela.data.preferences.UserSettings
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import com.noctuasilens.core.crypto.AndroidKeyStoreProvider
import com.noctuasilens.core.crypto.HardwareSecurityTier
import com.noctuasilens.core.design.NoctuaThemeTokens
import com.noctuasilens.core.design.designsystem.NoctuaGroupedSurface
import com.noctuasilens.core.design.designsystem.NoctuaHardwareSecurityBadge
import com.noctuasilens.core.design.designsystem.NoctuaListRow
import com.noctuasilens.core.design.designsystem.NoctuaPersonality
import com.noctuasilens.core.design.designsystem.NoctuaPersonalitySelector
import com.noctuasilens.core.design.designsystem.NoctuaSectionHeader
import com.noctuasilens.core.design.designsystem.NoctuaSecurityBadgeLevel
import com.noctuasilens.core.design.designsystem.NoctuaSegmentedFilter
import com.noctuasilens.core.design.designsystem.NoctuaSurfaceDivider
import com.noctuasilens.core.design.designsystem.noctuaPressScale
import com.noctuasilens.core.design.designsystem.rememberNoctuaHaptics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    settings: UserSettings,
    unlockedRankLevel: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPersonalityChange: (NoctuaPersonality) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoAuditChange: (Boolean) -> Unit,
    onShowSplashChange: (Boolean) -> Unit,
    onReplayGuide: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val spacing = NoctuaThemeTokens.spacing
    val shapes = NoctuaThemeTokens.shapes
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val isEnglish = lang == AppLanguage.ENGLISH
    val haptics = rememberNoctuaHaptics()
    var badgeLevel by remember { mutableStateOf(NoctuaSecurityBadgeLevel.UNKNOWN) }
    LaunchedEffect(context) {
        val tier = withContext(Dispatchers.IO) {
            runCatching { AndroidKeyStoreProvider.detectDeviceHardwareTier(context) }
                .getOrDefault(HardwareSecurityTier.UNKNOWN)
        }
        badgeLevel = when (tier) {
            HardwareSecurityTier.STRONGBOX -> NoctuaSecurityBadgeLevel.STRONGBOX
            HardwareSecurityTier.TEE_HARDWARE -> NoctuaSecurityBadgeLevel.TEE_HARDWARE
            HardwareSecurityTier.SOFTWARE -> NoctuaSecurityBadgeLevel.SOFTWARE
            HardwareSecurityTier.UNKNOWN -> NoctuaSecurityBadgeLevel.UNKNOWN
        }
    }
    val baseThemes = listOf(ThemeMode.SYSTEM, ThemeMode.DARK, ThemeMode.LIGHT)
    val proThemes = ThemeMode.entries.filter { it.isProTheme }

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = colors.background,
        checkedTrackColor = colors.accent,
        uncheckedThumbColor = colors.textMuted,
        uncheckedTrackColor = colors.surfaceElevated,
        uncheckedBorderColor = colors.surfaceBorder
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            horizontal = spacing.screenHorizontal,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("Configuración", "Settings"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tr(
                        "Personaliza la apariencia y el comportamiento local de Centinela.",
                        "Customize Centinela's appearance and local behavior."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Sección Idioma
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoctuaSectionHeader(title = tr("IDIOMA", "LANGUAGE"))
                Spacer(modifier = Modifier.height(6.dp))
                NoctuaSegmentedFilter(
                    options = AppLanguage.entries.map { it.nativeLabel },
                    selectedIndex = AppLanguage.entries.indexOf(settings.language).coerceAtLeast(0),
                    onOptionSelected = { index ->
                        onLanguageChange(AppLanguage.entries[index])
                    }
                )
            }
        }

        // Sección Personalidad
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoctuaSectionHeader(title = tr("Personalidad", "Personality"))
                Spacer(modifier = Modifier.height(6.dp))
                NoctuaPersonalitySelector(
                    selectedPersonality = settings.personality,
                    onSelectPersonality = onPersonalityChange,
                    classicTitle = tr("Clásica", "Classic"),
                    classicSubtitle = tr(
                        "Obsidiana sobria",
                        "Quiet obsidian"
                    ),
                    mangaTitle = "Manga",
                    mangaSubtitle = tr(
                        "Tinta y trama",
                        "Ink & halftone"
                    ),
                    tacticalTitle = tr("Táctico", "Tactical"),
                    tacticalSubtitle = tr(
                        "HUD oscuro y dial",
                        "Dark HUD & dial"
                    )
                )
            }
        }

        // Sección Apariencia
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoctuaSectionHeader(title = tr("APARIENCIA", "APPEARANCE"))
                Spacer(modifier = Modifier.height(6.dp))
                NoctuaSegmentedFilter(
                    options = baseThemes.map { it.localizedLabel(lang) },
                    selectedIndex = baseThemes.indexOf(settings.themeMode),
                    onOptionSelected = { index ->
                        onThemeModeChange(baseThemes[index])
                    }
                )
            }
        }

        // Sección Temas
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoctuaSectionHeader(title = tr("Temas", "Themes"))
                Spacer(modifier = Modifier.height(6.dp))

                NoctuaGroupedSurface {
                    val isBaseThemeActive = !settings.themeMode.isProTheme
                    NoctuaListRow(
                        title = tr("Menta Noctua", "Noctua Mint"),
                        subtitle = tr("Acento base del ecosistema", "Base ecosystem accent"),
                        showChevron = false,
                        trailingControl = if (isBaseThemeActive) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = tr("Seleccionado", "Selected"),
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            haptics.subtlePress()
                            onThemeModeChange(ThemeMode.DARK)
                        }
                    )
                    NoctuaSurfaceDivider(startIndent = 16.dp)

                    proThemes.forEachIndexed { index, mode ->
                        val unlocked = unlockedRankLevel >= mode.requiredRankLevel
                        val selected = settings.themeMode == mode
                        val reqRank = UserRank.fromLevel(mode.requiredRankLevel)
                        val reqRankTitle = reqRank.localizedTitle(lang)
                        val subtitleText = if (unlocked) {
                            tr("Desbloqueado ($reqRankTitle 100%)", "Unlocked ($reqRankTitle 100%)")
                        } else {
                            tr(
                                "Requiere completar Nivel ${reqRank.levelNumber} · $reqRankTitle",
                                "Requires completing Level ${reqRank.levelNumber} · $reqRankTitle"
                            )
                        }

                        NoctuaListRow(
                            title = mode.localizedLabel(lang),
                            subtitle = subtitleText,
                            showChevron = false,
                            trailingControl = {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = tr("Seleccionado", "Selected"),
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = tr("Bloqueado", "Locked"),
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                if (unlocked) {
                                    haptics.subtlePress()
                                    onThemeModeChange(mode)
                                } else {
                                    haptics.caution()
                                    Toast.makeText(
                                        context,
                                        trSync(
                                            "Completa el 100% del rango $reqRankTitle para desbloquear este tema",
                                            "Complete 100% of the $reqRankTitle rank to unlock this theme",
                                            lang
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )

                        if (index < proThemes.lastIndex) {
                            NoctuaSurfaceDivider(startIndent = 16.dp)
                        }
                    }
                }
            }
        }

        // Sección Comportamiento
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoctuaSectionHeader(title = tr("COMPORTAMIENTO", "BEHAVIOR"))
                Spacer(modifier = Modifier.height(6.dp))
                NoctuaGroupedSurface {
                    NoctuaListRow(
                        title = tr("Re-auditar al volver a la app", "Re-audit on return"),
                        subtitle = tr(
                            "Actualiza el diagnóstico automáticamente al regresar desde Ajustes del sistema.",
                            "Automatically refreshes the diagnosis when returning from system Settings."
                        ),
                        trailingControl = {
                            Switch(
                                checked = settings.autoAuditOnResume,
                                onCheckedChange = onAutoAuditChange,
                                colors = switchColors
                            )
                        }
                    )
                    NoctuaSurfaceDivider(startIndent = 16.dp)
                    NoctuaListRow(
                        title = tr("Pantalla de carga al iniciar", "Launch splash screen"),
                        subtitle = tr(
                            "Muestra la presentación breve de Centinela al abrir la aplicación.",
                            "Shows the brief Centinela intro animation when opening the app."
                        ),
                        trailingControl = {
                            Switch(
                                checked = settings.showSplashOnLaunch,
                                onCheckedChange = onShowSplashChange,
                                colors = switchColors
                            )
                        }
                    )
                    NoctuaSurfaceDivider(startIndent = 16.dp)
                    NoctuaListRow(
                        title = tr(
                            "Ver guía y recorrido interactivo",
                            "View guide & interactive tour"
                        ),
                        subtitle = tr(
                            "Repite la bienvenida y el tour paso a paso.",
                            "Replay the welcome and step-by-step tour."
                        ),
                        icon = Icons.Outlined.Explore,
                        iconTint = colors.accent,
                        hapticOnClick = true,
                        onClick = onReplayGuide
                    )
                    NoctuaSurfaceDivider(startIndent = 16.dp)
                    NoctuaListRow(
                        title = tr("Acerca de y Soporte", "About & Support"),
                        subtitle = tr(
                            "Diagnóstico local, FAQ, privacidad y contacto.",
                            "Local diagnostics, FAQ, privacy & contact."
                        ),
                        icon = Icons.Outlined.Info,
                        iconTint = colors.accent,
                        hapticOnClick = true,
                        onClick = onOpenAbout
                    )
                }
            }
        }

        // Sección Privacidad y Datos
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                NoctuaSectionHeader(title = tr("PRIVACIDAD Y DATOS", "PRIVACY & DATA"))
                Spacer(modifier = Modifier.height(6.dp))
                NoctuaGroupedSurface {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = tr("Sin cuentas ni telemetría", "No accounts or telemetry"),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        NoctuaHardwareSecurityBadge(
                            level = badgeLevel,
                            isEnglish = isEnglish
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tr(
                                "Todas las preferencias se guardan exclusivamente en este dispositivo. Centinela no solicita permisos de red ni envía información externa.",
                                "All preferences are stored exclusively on this device. Centinela requests no network permissions and sends no external data."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                haptics.subtlePress()
                                onResetDefaults()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .noctuaPressScale(),
                            shape = shapes.control,
                            border = BorderStroke(1.dp, colors.surfaceBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.textSecondary
                            )
                        ) {
                            Text(
                                text = tr("Restablecer valores predeterminados", "Reset to defaults"),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
