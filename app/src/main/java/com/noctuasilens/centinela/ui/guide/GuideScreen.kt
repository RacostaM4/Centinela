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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.LocalAppLanguage
import com.noctuasilens.centinela.core.i18n.tr
import com.noctuasilens.centinela.core.i18n.trSync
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

private fun emergencyPlaybooks(lang: AppLanguage): List<ThreatPlaybook> = listOf(
    ThreatPlaybook(
        title = trSync("Regla 3-2-1 de Respaldos Cifrados", "3-2-1 Encrypted Backup Rule", lang),
        summary = trSync(
            "Protege tus fotos, documentos y bóvedas frente a robo o daño total.",
            "Protect your photos, documents, and vaults from theft or total loss.",
            lang
        ),
        tactics = listOf(
            trSync(
                "3 copias de tus datos importantes: el original en uso más dos respaldos.",
                "3 copies of your important data: the live original plus two backups.",
                lang
            ),
            trSync(
                "2 medios distintos: por ejemplo, una unidad externa cifrada en casa y una nube con cifrado de extremo a extremo.",
                "2 different media types: for example, an encrypted external drive at home and an end-to-end encrypted cloud.",
                lang
            ),
            trSync(
                "1 copia fuera de tu ubicación física habitual, siempre cifrada antes de subirse.",
                "1 copy stored off-site, always encrypted before uploading.",
                lang
            )
        )
    ),
    ThreatPlaybook(
        title = trSync("Seguridad en Viajes y Redes Públicas", "Travel & Public Network Safety", lang),
        summary = trSync(
            "Prevención de Juice Jacking, redes gemelas maliciosas y robo en tránsito.",
            "Preventing juice jacking, evil-twin Wi-Fi networks, and theft while traveling.",
            lang
        ),
        tactics = listOf(
            trSync(
                "Evita conectar tu teléfono directamente a puertos USB públicos (aeropuertos, autobuses); usa tu propio cargador de pared o un bloqueador de datos USB.",
                "Avoid plugging directly into public USB ports (airports, buses); use your own wall charger or a USB data blocker.",
                lang
            ),
            trSync(
                "Mantén la Depuración USB apagada y usa datos móviles o un túnel VPN confiable en lugar de redes Wi-Fi abiertas.",
                "Keep USB Debugging off and use mobile data or a trusted VPN instead of open Wi-Fi networks.",
                lang
            ),
            trSync(
                "Antes de entrar a zonas concurridas, recuerda que puedes activar el Modo Bloqueo (Lockdown) para deshabilitar temporalmente la biometría.",
                "Before entering crowded areas, remember you can enable Lockdown Mode to temporarily disable biometrics.",
                lang
            )
        )
    ),
    ThreatPlaybook(
        title = trSync("Primeros 15 Minutos ante Robo o Extravío", "First 15 Minutes After Theft or Loss", lang),
        summary = trSync(
            "Protocolo de reacción rápida para blindar tus cuentas y bloquear el equipo.",
            "Rapid-response checklist to lock down your accounts and device.",
            lang
        ),
        tactics = listOf(
            trSync(
                "Guarda desde hoy tu código IMEI marcando *#06# en un lugar seguro fuera del teléfono.",
                "Save your IMEI code today by dialing *#06# in a safe place off your phone.",
                lang
            ),
            trSync(
                "Llama de inmediato a tu operadora móvil para suspender la línea/SIM y bloquear el IMEI; así impides que reciban códigos SMS de recuperación.",
                "Call your mobile carrier immediately to suspend your line/SIM and block the IMEI so thieves cannot receive SMS recovery codes.",
                lang
            ),
            trSync(
                "Desde otro dispositivo de confianza, entra a tu cuenta principal y cierra sesiones remotas o activa el borrado remoto del equipo.",
                "From another trusted device, sign in to your main account to revoke active sessions or trigger a remote wipe.",
                lang
            )
        )
    )
)

private fun recommendedTools(lang: AppLanguage): List<RecommendedTool> = listOf(
    RecommendedTool(
        category = trSync("Navegación y búsqueda privada", "Private browsing & search", lang),
        recommendation = trSync(
            "Brave / Firefox + Brave Search o DuckDuckGo",
            "Brave / Firefox + Brave Search or DuckDuckGo",
            lang
        ),
        whyPrivate = trSync(
            "Bloqueo nativo de rastreadores, huellas digitales (fingerprinting) y publicidad invasiva sin perfilar tus búsquedas.",
            "Built-in blocking of trackers, browser fingerprinting, and invasive ads without profiling your searches.",
            lang
        ),
        verifiedUrl = "https://play.google.com/store/apps/details?id=com.brave.browser"
    ),
    RecommendedTool(
        category = trSync("BÓVEDA DE CONTRASEÑAS", "PASSWORD VAULT", lang),
        recommendation = "Bitwarden / KeePassDX (Local)",
        whyPrivate = trSync(
            "Código abierto auditado independientemente con cifrado de conocimiento cero (Zero-Knowledge).",
            "Independently audited open-source code with zero-knowledge encryption.",
            lang
        ),
        verifiedUrl = "https://play.google.com/store/apps/details?id=com.x8bit.bitwarden"
    ),
    RecommendedTool(
        category = trSync("AUTENTICACIÓN 2FA (TOTP)", "2FA AUTHENTICATION (TOTP)", lang),
        recommendation = "Aegis Authenticator / Ente Auth",
        whyPrivate = trSync(
            "Bóveda cifrada con respaldos exportables bajo tu control, libre de rastreadores y código abierto.",
            "Encrypted vault with exportable backups under your control, tracker-free and open source.",
            lang
        ),
        verifiedUrl = "https://f-droid.org/packages/com.beemdevelopment.aegis/"
    ),
    RecommendedTool(
        category = trSync("TECLADO OFFLINE", "OFFLINE KEYBOARD", lang),
        recommendation = "HeliBoard / FUTO Keyboard",
        whyPrivate = trSync(
            "Funciona 100% sin permiso de Internet: nada de lo que escribes se envía a servidores en la nube.",
            "Works 100% without Internet permission: nothing you type ever leaves your device.",
            lang
        ),
        verifiedUrl = "https://f-droid.org/packages/helium314.keyboard/"
    ),
    RecommendedTool(
        category = trSync("CORREO, NUBE Y CALENDARIO E2EE", "E2EE EMAIL, CLOUD & CALENDAR", lang),
        recommendation = "Proton Suite / Tuta",
        whyPrivate = trSync(
            "Cifrado de extremo a extremo en correos, archivos y eventos donde ni el proveedor puede escanear tu contenido.",
            "End-to-end encryption for emails, files, and events so not even the provider can scan your content.",
            lang
        ),
        verifiedUrl = "https://play.google.com/store/apps/details?id=ch.protonmail.android"
    ),
    RecommendedTool(
        category = trSync("MENSAJERÍA PRIVADA CIFRADA", "ENCRYPTED PRIVATE MESSAGING", lang),
        recommendation = "Signal / SimpleX Chat",
        whyPrivate = trSync(
            "Protocolo criptográfico abierto con metadatos mínimos: nadie puede leer tus conversaciones ni vender tu grafo social.",
            "Open cryptographic protocol with minimal metadata: nobody can read your chats or sell your social graph.",
            lang
        ),
        verifiedUrl = "https://play.google.com/store/apps/details?id=org.thoughtcrime.securesms"
    )
)

private fun securityMyths(lang: AppLanguage): List<SecurityMyth> = listOf(
    SecurityMyth(
        myth = trSync(
            "“No soy famoso ni millonario, nadie querría hackearme”",
            "“I'm not famous or rich, nobody would target me”",
            lang
        ),
        reality = trSync(
            "La mayoría de los ataques actuales son automatizados y masivos: buscan vaciar cuentas bancarias, suplantar identidad para pedir préstamos o extorsionar contactos.",
            "Most modern attacks are automated and indiscriminate: they look to drain bank accounts, impersonate you for loans, or extort your contacts.",
            lang
        )
    ),
    SecurityMyth(
        myth = trSync(
            "“El modo incógnito del navegador me vuelve anónimo”",
            "“Browser incognito mode makes me anonymous”",
            lang
        ),
        reality = trSync(
            "Solo evita guardar el historial en tu propio teléfono. Tu operadora de Internet, la red Wi-Fi y los sitios que visitas siguen viendo tu actividad si no usas DNS cifrado o protección antirrastreo.",
            "It only stops your own phone from saving history. Your carrier, Wi-Fi network, and visited sites can still see your activity without encrypted DNS and anti-tracking.",
            lang
        )
    ),
    SecurityMyth(
        myth = trSync(
            "“Recibir códigos por SMS es suficiente seguridad 2FA”",
            "“SMS codes are enough for 2FA security”",
            lang
        ),
        reality = trSync(
            "Los mensajes SMS viajan sin cifrado de extremo a extremo y son vulnerables al clonado o robo de tarjeta SIM. Una app autenticadora TOTP genera los códigos dentro de tu dispositivo.",
            "SMS messages are not end-to-end encrypted and are vulnerable to SIM cloning or swapping. A TOTP authenticator app generates codes locally on your device.",
            lang
        )
    )
)

private fun glossaryTerms(lang: AppLanguage): List<GlossaryTerm> = listOf(
    GlossaryTerm(
        term = "FBE (File-Based Encryption)",
        definition = trSync(
            "Cifrado basado en archivos de Android: cada archivo se cifra con llaves distintas vinculadas a tu contraseña y chip de seguridad.",
            "Android's file-based encryption: each file is encrypted with distinct keys tied to your passcode and security chip.",
            lang
        )
    ),
    GlossaryTerm(
        term = "DNS-over-TLS (DoT)",
        definition = trSync(
            "Protocolo que cifra las consultas de nombres de dominio para que tu proveedor de red no espíe ni altere los sitios que visitas.",
            "A protocol that encrypts domain name lookups so your network provider cannot snoop on or alter the sites you visit.",
            lang
        )
    ),
    GlossaryTerm(
        term = trSync("TOTP (2FA sin SMS)", "TOTP (SMS-free 2FA)", lang),
        definition = trSync(
            "Códigos temporales de un solo uso generados matemáticamente en tu dispositivo cada 30 segundos sin depender de la red celular.",
            "Temporary one-time codes generated mathematically on your device every 30 seconds without relying on cellular service.",
            lang
        )
    ),
    GlossaryTerm(
        term = trSync("Metadatos EXIF", "EXIF Metadata", lang),
        definition = trSync(
            "Información invisible incrustada dentro de una fotografía (coordenadas GPS exactas, fecha, hora y modelo de teléfono).",
            "Invisible information embedded inside a photo (exact GPS coordinates, date, time, and phone model).",
            lang
        )
    ),
    GlossaryTerm(
        term = trSync("Stalkerware / Abuso de Accesibilidad", "Stalkerware / Accessibility Abuse", lang),
        definition = trSync(
            "Software espía que abusa del permiso de Accesibilidad de Android para leer la pantalla en vivo eludiendo el cifrado de las apps.",
            "Spyware that abuses Android's Accessibility permission to read your screen live, bypassing app encryption.",
            lang
        )
    )
)

@Composable
fun GuideScreen(
    modifier: Modifier = Modifier
) {
    val colors = CentinelaThemeTokens.colors
    val lang = LocalAppLanguage.current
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

    val allThreats = remember(lang) { ThreatGuideCatalog.threatsFor(lang) }
    val filteredThreats = remember(selectedSeverity, lang) {
        val all = ThreatGuideCatalog.threatsFor(lang)
        if (selectedSeverity == null) {
            all
        } else {
            all.filter { it.severity == selectedSeverity }
        }
    }
    val playbooks = remember(lang) { emergencyPlaybooks(lang) }
    val tools = remember(lang) { recommendedTools(lang) }
    val myths = remember(lang) { securityMyths(lang) }
    val glossary = remember(lang) { glossaryTerms(lang) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = tr("Sabiduría Digital", "Digital Wisdom"),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(
                    "13 videoguías offline contra amenazas reales, protocolos de emergencia y glosario de ciberseguridad.",
                    "13 offline video guides on real-world threats, emergency playbooks, and a cybersecurity glossary."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        // 1. Guía de Amenazas Reales con 13 videos integrados 100% offline
        item {
            GuideSectionHeader(
                icon = Icons.Outlined.Shield,
                title = tr("Guía de Amenazas Reales", "Real-World Threat Guide"),
                subtitle = tr(
                    "13 videoguías narradas 100% offline con ejemplos claros, riesgos y protección.",
                    "13 narrated offline video guides with clear examples, risks, and protection steps."
                )
            )
        }

        item {
            val allCount = allThreats.size
            val critCount = allThreats.count { it.severity == ThreatSeverity.CRITICA }
            val highCount = allThreats.count { it.severity == ThreatSeverity.ALTA }
            val medCount = allThreats.count { it.severity == ThreatSeverity.MEDIA }
            val filterOptions = listOf(
                null to "${tr("Todas", "All")} ($allCount)",
                ThreatSeverity.CRITICA to "${ThreatSeverity.CRITICA.localizedLabel(lang)} ($critCount)",
                ThreatSeverity.ALTA to "${ThreatSeverity.ALTA.localizedLabel(lang)} ($highCount)",
                ThreatSeverity.MEDIA to "${ThreatSeverity.MEDIA.localizedLabel(lang)} ($medCount)"
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filterOptions, key = { it.first?.name ?: "ALL" }) { (severity, label) ->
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
                title = tr("Protocolos de Emergencia", "Emergency Playbooks"),
                subtitle = tr(
                    "Guías rápidas ante robo, viajes y respaldos cifrados.",
                    "Quick guides for theft, travel, and encrypted backups."
                )
            )
        }

        items(playbooks, key = { it.title }) { playbook ->
            ExpandablePlaybookCard(playbook = playbook)
        }

        // 2. Ecosistema de Privacidad Recomendado por Noctua Security
        item {
            Spacer(modifier = Modifier.height(6.dp))
            GuideSectionHeader(
                icon = Icons.Outlined.Verified,
                title = tr("Alternativas Privadas Recomendadas", "Recommended Private Alternatives"),
                subtitle = tr(
                    "Selección auditada actual (camino al futuro ecosistema propio de Noctua Security).",
                    "Curated audited picks on the road to the Noctua Security ecosystem."
                )
            )
        }

        items(tools, key = { it.verifiedUrl }) { tool ->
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
                        text = tr("Ver fuente oficial ($storeTarget)", "Official source ($storeTarget)"),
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
                title = tr("Mitos vs. Realidad", "Myths vs. Reality"),
                subtitle = tr(
                    "Errores comunes que dejan expuestos a la mayoría de usuarios.",
                    "Common misconceptions that leave most users exposed."
                )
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
                myths.forEachIndexed { index, item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${tr("MITO", "MYTH")}: ${item.myth}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.securityAmber
                        )
                        Text(
                            text = "${tr("REALIDAD", "REALITY")}: ${item.reality}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                    if (index < myths.lastIndex) {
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
                title = tr("Glosario Esencial", "Essential Glossary"),
                subtitle = tr(
                    "Conceptos técnicos explicados de forma directa.",
                    "Technical concepts explained in plain language."
                )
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
                glossary.forEachIndexed { index, item ->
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
                    if (index < glossary.lastIndex) {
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
                title = tr("Filosofía On-Device", "On-Device Philosophy"),
                subtitle = tr(
                    "Compromiso verificable de Noctua Security.",
                    "Noctua Security's verifiable commitment."
                )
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
                    text = "Centinela · by Noctua Security",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tr("La sabiduría es tu mejor defensa", "Wisdom is your best defense"),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tr(
                        "100% On-Device: sin permiso de Internet, sin cuentas, sin telemetría ni servidores externos. Toda auditoría ocurre localmente en tu teléfono.",
                        "100% On-Device: no Internet permission, no accounts, no telemetry, and no external servers. Every audit runs locally on your phone."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tr(
                        "Desarrollado por René Omar Acosta · Noctua Security",
                        "Developed by René Omar Acosta · Noctua Security"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(
                        "Versión $versionName · Código abierto bajo licencia MIT.",
                        "Version $versionName · Open source under MIT license."
                    ),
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
                        text = tr("Más información en GitHub", "More info on GitHub"),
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
    val lang = LocalAppLanguage.current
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
                            text = threat.severity.localizedLabel(lang).uppercase(),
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
                text = tr("Videoguía narrada · 100% offline", "Narrated video guide · 100% offline"),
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
                    text = tr("Ver video", "Watch video"),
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
