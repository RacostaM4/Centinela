package com.noctuasilens.centinela.ui.rewards

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.R
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.rewards.WallpaperGenerator
import com.noctuasilens.centinela.domain.model.GlobalStanding
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.centinela.ui.ranks.components.RankEmblem
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens
import kotlinx.coroutines.launch
import java.security.SecureRandom
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankCardPreviewSheet(
    rank: UserRank,
    standing: GlobalStanding,
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rankTitle = rank.localizedTitle(lang)
    val rankSubtitle = rank.localizedSubtitle(lang)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = tr("TARJETA DE LOGRO", "ACHIEVEMENT CARD"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )

            // Vista previa fiel a la tarjeta PNG descargable (1080x1350)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0A0E14))
                    .border(1.dp, Color(0xFF233042), RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                // Esquina superior izquierda: Ícono oficial de la app + Centinela
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A1624)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = tr("Ícono de Centinela", "Centinela icon"),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Centinela",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFFF1F5F9)
                    )
                }

                // Centro: Emblema grande + posición mundial debajo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 34.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RankEmblem(
                        rank = rank,
                        isActive = true,
                        size = 140.dp,
                        forceBrandCyan = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x2238BDF8))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tr(
                                "TOP ${standing.topPercent}% MUNDIAL",
                                "TOP ${standing.topPercent}% WORLDWIDE"
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = Color(0xFF38BDF8)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = tr("Rango $rankTitle", "$rankTitle Rank"),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFFF1F5F9),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = tr(
                            "Por encima del ${standing.aheadOfPercent}% en higiene digital",
                            "Ahead of ${standing.aheadOfPercent}% in digital hygiene"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = tr(
                            "Nivel ${rank.levelNumber} · $rankSubtitle",
                            "Level ${rank.levelNumber} · $rankSubtitle"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }

                // Esquina inferior derecha: By Noctua Security
                Text(
                    text = "By Noctua Security",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF64748B),
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            WallpaperGenerator.saveRankCardImage(context, rank, standing)
                                .onSuccess { fileName ->
                                    Toast.makeText(
                                        context,
                                        trSync(
                                            "Tarjeta guardada en Galería/Centinela ($fileName)",
                                            "Card saved to Gallery/Centinela ($fileName)",
                                            lang
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        trSync(
                                            "No se pudo guardar la tarjeta",
                                            "Could not save card",
                                            lang
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.surfaceBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.textPrimary
                    )
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Descargar", "Download"))
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            WallpaperGenerator.shareRankCardImage(context, rank, standing)
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        trSync(
                                            "No se pudo compartir la tarjeta",
                                            "Could not share card",
                                            lang
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.accentSurface,
                        contentColor = colors.accent
                    )
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Compartir", "Share"))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordGeneratorSheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var length by remember { mutableFloatStateOf(16f) }
    var useUpper by remember { mutableStateOf(true) }
    var useNumbers by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }
    var generatedPassword by remember {
        mutableStateOf(generateSecurePassword(16, true, true, true))
    }

    fun regenerate() {
        generatedPassword = generateSecurePassword(
            length = length.roundToInt(),
            includeUpper = useUpper,
            includeNumbers = useNumbers,
            includeSymbols = useSymbols
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = tr("ARSENAL · GENERADOR OFFLINE", "ARSENAL · OFFLINE GENERATOR"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )
            Text(
                text = tr("Generador de Contraseñas", "Password Generator"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = tr(
                    "Generada localmente con SecureRandom. Nunca sale de tu dispositivo.",
                    "Generated locally with SecureRandom. Never leaves your device."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = generatedPassword,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.textPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { regenerate() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.surfaceBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary)
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Nueva", "New"))
                }

                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Centinela Password", generatedPassword))
                        Toast.makeText(
                            context,
                            trSync(
                                "Contraseña copiada al portapapeles",
                                "Password copied to clipboard",
                                lang
                            ),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.accentSurface,
                        contentColor = colors.accent
                    )
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Copiar", "Copy"))
                }
            }

            HorizontalDivider(color = colors.surfaceBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    tr("Longitud", "Length"),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    tr(
                        "${length.roundToInt()} caracteres",
                        "${length.roundToInt()} characters"
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accent
                )
            }

            Slider(
                value = length,
                onValueChange = {
                    length = it
                    regenerate()
                },
                valueRange = 12f..32f,
                steps = 19,
                colors = SliderDefaults.colors(
                    thumbColor = colors.accent,
                    activeTrackColor = colors.accent
                )
            )

            GeneratorToggle(tr("Mayúsculas (A-Z)", "Uppercase (A-Z)"), useUpper) { useUpper = it; regenerate() }
            GeneratorToggle(tr("Números (0-9)", "Numbers (0-9)"), useNumbers) { useNumbers = it; regenerate() }
            GeneratorToggle(tr("Símbolos (!@#$%&*)", "Symbols (!@#$%&*)"), useSymbols) { useSymbols = it; regenerate() }
        }
    }
}

@Composable
private fun GeneratorToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.background,
                checkedTrackColor = colors.accent
            )
        )
    }
}

private fun generateSecurePassword(
    length: Int,
    includeUpper: Boolean,
    includeNumbers: Boolean,
    includeSymbols: Boolean
): String {
    val lower = "abcdefghijkmnopqrstuvwxyz"
    val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    val digits = "23456789"
    val symbols = "!@#\$%&*?-_=+"

    val pool = buildString {
        append(lower)
        if (includeUpper) append(upper)
        if (includeNumbers) append(digits)
        if (includeSymbols) append(symbols)
    }

    val random = SecureRandom()
    val chars = CharArray(length) { pool[random.nextInt(pool.length)] }
    return String(chars)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyProtocolSheet(
    onDismiss: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val steps = listOf(
        tr(
            "Bloquea tu línea SIM / eSIM llamando de inmediato a tu operadora para evitar robo de SMS y llamadas.",
            "Lock your SIM / eSIM by calling your carrier immediately to prevent SMS and call hijacking."
        ),
        tr(
            "Ingresa a Google Find My Device desde otro equipo para bloquear o borrar el dispositivo remotamente.",
            "Open Google Find My Device from another device to lock or erase the phone remotely."
        ),
        tr(
            "Cierra sesiones activas en tu correo principal (Gmail / Proton) y cambia su contraseña.",
            "Sign out active sessions on your primary email (Gmail / Proton) and change its password."
        ),
        tr(
            "Contacta a tus bancos para suspender la app móvil y tarjetas digitales vinculadas.",
            "Contact your banks to suspend the mobile app and linked digital cards."
        ),
        tr(
            "Revoca sesiones en WhatsApp, Telegram y redes sociales; activa o verifica tu PIN de 2 pasos.",
            "Revoke sessions in WhatsApp, Telegram, and social media; enable or verify your 2-step PIN."
        ),
        tr(
            "Reporta el IMEI del equipo como robado ante tu operadora y autoridades.",
            "Report the device's IMEI as stolen to your carrier and authorities."
        )
    )
    val checkedStates = remember { mutableStateListOf(*Array(steps.size) { false }) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceCard,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tr(
                    "ARSENAL · RESPUESTA ANTE INCIDENTES",
                    "ARSENAL · INCIDENT RESPONSE"
                ),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.accent
            )
            Text(
                text = tr(
                    "Protocolo ante robo o extravío",
                    "Theft or Loss Protocol"
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = tr(
                    "Orden de prioridad para los primeros 5 minutos si pierdes acceso físico a tu teléfono.",
                    "Priority order for the first 5 minutes if you lose physical access to your phone."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            HorizontalDivider(color = colors.surfaceBorder)

            steps.forEachIndexed { index, text ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .clickable { checkedStates[index] = !checkedStates[index] }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checkedStates[index],
                        onCheckedChange = { checkedStates[index] = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.securityGreen,
                            uncheckedColor = colors.textMuted
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (checkedStates[index]) colors.textMuted else colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
