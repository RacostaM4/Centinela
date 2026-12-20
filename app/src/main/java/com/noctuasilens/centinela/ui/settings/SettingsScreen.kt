package com.noctuasilens.centinela.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
fun SettingsScreen(
    settings: UserSettings,
    unlockedRankLevel: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoAuditChange: (Boolean) -> Unit,
    onShowSplashChange: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val baseThemes = listOf(ThemeMode.SYSTEM, ThemeMode.DARK, ThemeMode.LIGHT)
    val proThemes = ThemeMode.entries.filter { it.isProTheme }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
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

        // Sección Idioma
        item {
            SettingsCard(title = tr("IDIOMA", "LANGUAGE")) {
                Text(
                    text = tr("Idioma de la aplicación", "App language"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tr(
                        "Cambia entre Español e Inglés al instante sin reiniciar la app.",
                        "Switch between Spanish and English instantly without restarting."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.surfaceBorder, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppLanguage.entries.forEach { option ->
                        val selected = settings.language == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) colors.accentSurface else colors.surfaceElevated
                                )
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            1.dp,
                                            colors.accent.copy(alpha = 0.4f),
                                            RoundedCornerShape(8.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onLanguageChange(option) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.nativeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.accent else colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Sección Apariencia
        item {
            SettingsCard(title = tr("APARIENCIA", "APPEARANCE")) {
                Text(
                    text = tr("Tema base", "Base theme"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tr(
                        "Elige entre modo oscuro, claro o seguir el tema del sistema.",
                        "Choose dark mode, light mode, or follow your system theme."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.surfaceBorder, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    baseThemes.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) colors.accentSurface else colors.surfaceElevated
                                )
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            1.dp,
                                            colors.accent.copy(alpha = 0.4f),
                                            RoundedCornerShape(8.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.localizedLabel(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.accent else colors.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.surfaceBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = tr("Temas desbloqueables por rango", "Rank-unlockable themes"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    proThemes.forEach { mode ->
                        val unlocked = unlockedRankLevel >= mode.requiredRankLevel
                        val selected = settings.themeMode == mode
                        val reqRank = UserRank.fromLevel(mode.requiredRankLevel)
                        val reqRankTitle = reqRank.localizedTitle(lang)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) colors.accentSurface else colors.surfaceElevated)
                                .border(
                                    1.dp,
                                    if (selected) colors.accent.copy(alpha = 0.45f) else colors.surfaceBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (unlocked) {
                                        onThemeModeChange(mode)
                                    } else {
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
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = mode.localizedLabel(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) colors.textPrimary else colors.textMuted
                                )
                                Text(
                                    text = if (unlocked) {
                                        tr("Desbloqueado ($reqRankTitle 100%)", "Unlocked ($reqRankTitle 100%)")
                                    } else {
                                        tr(
                                            "Requiere completar Nivel ${reqRank.levelNumber} · $reqRankTitle",
                                            "Requires completing Level ${reqRank.levelNumber} · $reqRankTitle"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }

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
                        }
                    }
                }
            }
        }

        // Sección Auditoría y Comportamiento
        item {
            SettingsCard(title = tr("COMPORTAMIENTO", "BEHAVIOR")) {
                SettingsToggleRow(
                    title = tr("Re-auditar al volver a la app", "Re-audit on return"),
                    description = tr(
                        "Actualiza el diagnóstico automáticamente al regresar desde Ajustes del sistema.",
                        "Automatically refreshes the diagnosis when returning from system Settings."
                    ),
                    checked = settings.autoAuditOnResume,
                    onCheckedChange = onAutoAuditChange
                )

                HorizontalDivider(
                    color = colors.surfaceBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                SettingsToggleRow(
                    title = tr("Pantalla de carga al iniciar", "Launch splash screen"),
                    description = tr(
                        "Muestra la presentación breve de Centinela al abrir la aplicación.",
                        "Shows the brief Centinela intro animation when opening the app."
                    ),
                    checked = settings.showSplashOnLaunch,
                    onCheckedChange = onShowSplashChange
                )
            }
        }

        // Sección Privacidad y Restablecer
        item {
            SettingsCard(title = tr("PRIVACIDAD Y DATOS", "PRIVACY & DATA")) {
                Text(
                    text = tr("Sin cuentas ni telemetría", "No accounts or telemetry"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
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
                    onClick = onResetDefaults,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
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

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.accent
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.background,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.surfaceElevated,
                uncheckedBorderColor = colors.surfaceBorder
            )
        )
    }
}
