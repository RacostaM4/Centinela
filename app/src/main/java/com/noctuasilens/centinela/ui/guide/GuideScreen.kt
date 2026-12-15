package com.noctuasilens.centinela.ui.guide

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.ui.theme.CentinelaThemeTokens

private const val GITHUB_REPO_URL = "https://github.com/RacostaM4/Centinela"

private data class ThreatPlaybook(
    val title: String,
    val summary: String,
    val tactics: List<String>
)

private data class RecommendedTool(
    val category: String,
    val recommendation: String,
    val whyPrivate: String,
    val verifiedUrl: String
)

private data class GlossaryTerm(
    val term: String,
    val definition: String
)

private data class SecurityMyth(
    val myth: String,
    val reality: String
)

private val emergencyPlaybooks = listOf(
    ThreatPlaybook(
        title = "Regla 3-2-1 de Respaldos Cifrados",
        summary = "Protege tus fotos, documentos y bóvedas frente a robo o daño total.",
        tactics = listOf(
            "3 copias de tus datos importantes: el original en uso más dos respaldos.",
            "2 medios distintos: por ejemplo, una unidad externa cifrada en casa y una nube con cifrado de extremo a extremo.",
            "1 copia fuera de tu ubicación física habitual, siempre cifrada antes de subirse."
        )
    ),
    ThreatPlaybook(
        title = "Seguridad en Viajes y Redes Públicas",
        summary = "Prevención de Juice Jacking, redes gemelas maliciosas y robo en tránsito.",
        tactics = listOf(
            "Evita conectar tu teléfono directamente a puertos USB públicos (aeropuertos, autobuses); usa tu propio cargador de pared o un bloqueador de datos USB.",
            "Mantén la Depuración USB apagada y usa datos móviles o un túnel VPN confiable en lugar de redes Wi-Fi abiertas.",
            "Antes de entrar a zonas concurridas, recuerda que puedes activar el Modo Bloqueo (Lockdown) para deshabilitar temporalmente la biometría."
        )
    ),
    ThreatPlaybook(
        title = "Primeros 15 Minutos ante Robo o Extravío",
        summary = "Protocolo de reacción rápida para blindar tus cuentas y bloquear el equipo.",
        tactics = listOf(
            "Guarda desde hoy tu código IMEI marcando *#06# en un lugar seguro fuera del teléfono.",
            "Llama de inmediato a tu operadora móvil para suspender la línea/SIM y bloquear el IMEI; así impides que reciban códigos SMS de recuperación.",
            "Desde otro dispositivo de confianza, entra a tu cuenta principal y cierra sesiones remotas o activa el borrado remoto del equipo."
        )
    )
)

private val recommendedTools = listOf(
    RecommendedTool(
        category = "NAVEGACIÓN Y BÚSQUEDA PRIVADA",
        recommendation = "Brave / Firefox + Brave Search o DuckDuckGo",
        whyPrivate = "Bloqueo nativo de rastreadores, huellas digitales (fingerprinting) y publicidad invasiva sin perfilar tus búsquedas.",
        verifiedUrl = "https://play.google.com/store/apps/details?id=com.brave.browser"
    ),
    RecommendedTool(
        category = "BÓVEDA DE CONTRASEÑAS",
        recommendation = "Bitwarden / KeePassDX (Local)",
        whyPrivate = "Código abierto auditado independientemente con cifrado de conocimiento cero (Zero-Knowledge).",
        verifiedUrl = "https://play.google.com/store/apps/details?id=com.x8bit.bitwarden"
    ),
    RecommendedTool(
        category = "AUTENTICACIÓN 2FA (TOTP)",
        recommendation = "Aegis Authenticator / Ente Auth",
        whyPrivate = "Bóveda cifrada con respaldos exportables bajo tu control, libre de rastreadores y código abierto.",
        verifiedUrl = "https://f-droid.org/packages/com.beemdevelopment.aegis/"
    ),
    RecommendedTool(
        category = "TECLADO OFFLINE",
        recommendation = "HeliBoard / FUTO Keyboard",
        whyPrivate = "Funciona 100% sin permiso de Internet: nada de lo que escribes se envía a servidores en la nube.",
        verifiedUrl = "https://f-droid.org/packages/helium314.keyboard/"
    ),
    RecommendedTool(
        category = "CORREO, NUBE Y CALENDARIO E2EE",
        recommendation = "Proton Suite / Tuta",
        whyPrivate = "Cifrado de extremo a extremo en correos, archivos y eventos donde ni el proveedor puede escanear tu contenido.",
        verifiedUrl = "https://play.google.com/store/apps/details?id=ch.protonmail.android"
    ),
    RecommendedTool(
        category = "MENSAJERÍA PRIVADA CIFRADA",
        recommendation = "Signal / SimpleX Chat",
        whyPrivate = "Protocolo criptográfico abierto con metadatos mínimos: nadie puede leer tus conversaciones ni vender tu grafo social.",
        verifiedUrl = "https://play.google.com/store/apps/details?id=org.thoughtcrime.securesms"
    )
)

private val securityMyths = listOf(
    SecurityMyth(
        myth = "“No soy famoso ni millonario, nadie querría hackearme”",
        reality = "La mayoría de los ataques actuales son automatizados y masivos: buscan vaciar cuentas bancarias, suplantar identidad para pedir préstamos o extorsionar contactos."
    ),
    SecurityMyth(
        myth = "“El modo incógnito del navegador me vuelve anónimo”",
        reality = "Solo evita guardar el historial en tu propio teléfono. Tu operadora de Internet, la red Wi-Fi y los sitios que visitas siguen viendo tu actividad si no usas DNS cifrado o protección antirrastreo."
    ),
    SecurityMyth(
        myth = "“Recibir códigos por SMS es suficiente seguridad 2FA”",
        reality = "Los mensajes SMS viajan sin cifrado de extremo a extremo y son vulnerables al clonado o robo de tarjeta SIM. Una app autenticadora TOTP genera los códigos dentro de tu dispositivo."
    )
)

private val glossaryTerms = listOf(
    GlossaryTerm(
        term = "FBE (File-Based Encryption)",
        definition = "Cifrado basado en archivos de Android: cada archivo se cifra con llaves distintas vinculadas a tu contraseña y chip de seguridad."
    ),
    GlossaryTerm(
        term = "DNS-over-TLS (DoT)",
        definition = "Protocolo que cifra las consultas de nombres de dominio para que tu proveedor de red no espíe ni altere los sitios que visitas."
    ),
    GlossaryTerm(
        term = "TOTP (2FA sin SMS)",
        definition = "Códigos temporales de un solo uso generados matemáticamente en tu dispositivo cada 30 segundos sin depender de la red celular."
    ),
    GlossaryTerm(
        term = "Metadatos EXIF",
        definition = "Información invisible incrustada dentro de una fotografía (coordenadas GPS exactas, fecha, hora y modelo de teléfono)."
    ),
    GlossaryTerm(
        term = "Stalkerware / Abuso de Accesibilidad",
        definition = "Software espía que abusa del permiso de Accesibilidad de Android para leer la pantalla en vivo eludiendo el cifrado de las apps."
    )
)

@Composable
fun GuideScreen(
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val versionName = remember(context) {
        runCatching {
            val pm = context.packageManager
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            packageInfo.versionName?.takeIf { it.isNotBlank() } ?: "0.3.1-beta"
        }.getOrDefault("0.3.1-beta")
    }
    var selectedSeverity by remember { mutableStateOf<ThreatSeverity?>(null) }
    var activeVideoThreat by remember { mutableStateOf<ThreatGuideItem?>(null) }

    val filteredThreats = remember(selectedSeverity) {
        if (selectedSeverity == null) {
            ThreatGuideCatalog.threats
        } else {
            ThreatGuideCatalog.threats.filter { it.severity == selectedSeverity }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Sabiduría Digital",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "13 videoguías offline contra amenazas reales, protocolos de emergencia y glosario de ciberseguridad.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        // 1. Guía de Amenazas Reales con 13 videos integrados 100% offline
        item {
            GuideSectionHeader(
                icon = Icons.Outlined.Shield,
                title = "Guía de Amenazas Reales",
                subtitle = "13 videos integrados 100% offline con ejemplos claros, riesgos y protección."
            )
        }

        item {
            val allCount = ThreatGuideCatalog.threats.size
            val critCount = ThreatGuideCatalog.threats.count { it.severity == ThreatSeverity.CRITICA }
            val highCount = ThreatGuideCatalog.threats.count { it.severity == ThreatSeverity.ALTA }
            val medCount = ThreatGuideCatalog.threats.count { it.severity == ThreatSeverity.MEDIA }
            val filterOptions = listOf(
                null to "Todas ($allCount)",
                ThreatSeverity.CRITICA to "Crítico ($critCount)",
                ThreatSeverity.ALTA to "Alto ($highCount)",
                ThreatSeverity.MEDIA to "Medio ($medCount)"
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filterOptions, key = { it.second }) { (severity, label) ->
                    val isSelected = selectedSeverity == severity
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) colors.accent else colors.surfaceCard)
                            .border(
                                1.dp,
                                if (isSelected) colors.accent else colors.surfaceBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedSeverity = severity }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) colors.onAccent else colors.textSecondary
                        )
                    }
                }
            }
        }

        items(filteredThreats, key = { it.id }) { threat ->
            ThreatVideoGuideCard(
                threat = threat,
                onPlayVideo = { activeVideoThreat = threat }
            )
        }

        // 1b. Protocolos de Emergencia y Respaldos
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GuideSectionHeader(
                icon = Icons.Outlined.Book,
                title = "Protocolos de Emergencia",
                subtitle = "Guías rápidas ante robo, viajes y respaldos cifrados."
            )
        }

        items(emergencyPlaybooks, key = { it.title }) { playbook ->
            ExpandablePlaybookCard(playbook = playbook)
        }

        // 2. Ecosistema de Privacidad Recomendado por Noctua Security
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GuideSectionHeader(
                icon = Icons.Outlined.Verified,
                title = "Alternativas Privadas Recomendadas",
                subtitle = "Selección auditada actual (camino al futuro ecosistema propio de Noctua Security)."
            )
        }

        items(recommendedTools, key = { it.category }) { tool ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = tool.category,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = colors.accent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tool.recommendation,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tool.whyPrivate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                val storeTarget = if (tool.verifiedUrl.contains("f-droid.org")) "F-Droid" else "Play Store"
                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(tool.verifiedUrl) } },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.accentSurface,
                        contentColor = colors.accent
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ver fuente oficial ($storeTarget)",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // 3. Mitos vs. Realidad
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GuideSectionHeader(
                icon = Icons.Outlined.Lightbulb,
                title = "Mitos vs. Realidad",
                subtitle = "Errores comunes que dejan expuestos a la mayoría de usuarios."
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                securityMyths.forEachIndexed { index, item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MITO: ${item.myth}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.securityAmber
                        )
                        Text(
                            text = "REALIDAD: ${item.reality}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                    if (index < securityMyths.lastIndex) {
                        HorizontalDivider(color = colors.surfaceBorder)
                    }
                }
            }
        }

        // 4. Glosario Esencial
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GuideSectionHeader(
                icon = Icons.Outlined.MenuBook,
                title = "Glosario Esencial",
                subtitle = "Conceptos técnicos explicados de forma directa."
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                glossaryTerms.forEachIndexed { index, item ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.term,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.accent
                        )
                        Text(
                            text = item.definition,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    if (index < glossaryTerms.lastIndex) {
                        HorizontalDivider(color = colors.surfaceBorder)
                    }
                }
            }
        }

        // 4. Filosofía y Acerca de Noctua Security
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GuideSectionHeader(
                icon = Icons.Outlined.GppGood,
                title = "Filosofía On-Device",
                subtitle = "Compromiso verificable de Noctua Security."
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard)
                    .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "CENTINELA · BY NOCTUA SECURITY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "La sabiduría es tu mejor defensa",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "100% On-Device: sin permiso de Internet, sin cuentas, sin telemetría ni servidores externos. Toda auditoría ocurre localmente en tu teléfono.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Desarrollado por René Omar Acosta · Noctua Security",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Versión $versionName · Código abierto bajo licencia MIT.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { runCatching { uriHandler.openUri(GITHUB_REPO_URL) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Más información en GitHub",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    activeVideoThreat?.let { threat ->
        ThreatVideoPlayerSheet(
            threat = threat,
            onDismiss = { activeVideoThreat = null }
        )
    }
}

@Composable
private fun ThreatVideoGuideCard(
    threat: ThreatGuideItem,
    onPlayVideo: () -> Unit
) {
    val colors = CentinelaThemeTokens.colors
    val severityColor = when (threat.severity) {
        ThreatSeverity.CRITICA -> colors.securityRed
        ThreatSeverity.ALTA -> colors.securityAmber
        ThreatSeverity.MEDIA -> colors.accent
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
            .clickable { onPlayVideo() }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThreatEmblem(
                threatId = threat.id,
                accentColor = threat.accentColor,
                size = 50.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = threat.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(severityColor.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = threat.severity.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = severityColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = threat.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }

        Text(
            text = threat.whatIs,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textMuted
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Video offline · 0:26 + voz opcional",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Button(
                onClick = onPlayVideo,
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayCircleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ver video",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun GuideSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = CentinelaThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.accentSurface)
                .border(1.dp, colors.accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted
            )
        }
    }
}

@Composable
private fun ExpandablePlaybookCard(playbook: ThreatPlaybook) {
    val colors = CentinelaThemeTokens.colors
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceCard)
            .border(1.dp, colors.surfaceBorder, RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Book,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playbook.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = playbook.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = colors.textMuted
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = colors.surfaceBorder)
                playbook.tactics.forEach { tactic ->
                    Text(
                        text = "• $tactic",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}
