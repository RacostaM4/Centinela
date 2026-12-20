package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RecommendedAppOption
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Vigilante): Cifrado en Tránsito (Túnel VPN)
 * Componente SDK: ConnectivityManager / NetworkCapabilities.TRANSPORT_VPN + PackageManager
 */
class VpnTunnelAuditor : SecurityAuditor {
    override val checkId: String = "vpn_tunnel"

    private fun buildBaseOptions(): List<RecommendedAppOption> = listOf(
        RecommendedAppOption(
            name = "Mullvad VPN",
            packageNames = listOf("net.mullvad.mullvadvpn"),
            points = 6,
            tierLabel = trSync("Recomendada Noctua · +6 pts", "Noctua Recommended · +6 pts"),
            reason = trSync(
                "Sin correo ni registro de datos personales (cuenta numérica anónima), código abierto y auditorías externas constantes.",
                "No email or personal data registration (anonymous numbered account), open source, and regular external audits."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=net.mullvad.mullvadvpn",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Proton VPN",
            packageNames = listOf("ch.protonvpn.android"),
            points = 5,
            tierLabel = trSync("Muy recomendada · +5 pts", "Highly recommended · +5 pts"),
            reason = trSync(
                "Política estricta no-logs auditada, código abierto y plan gratuito real sin venta de datos ni anuncios.",
                "Audited strict no-logs policy, open source, and a real free tier with no data selling or ads."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=ch.protonvpn.android",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "IVPN",
            packageNames = listOf("net.ivpn.client"),
            points = 5,
            tierLabel = trSync("Buena opción · +5 pts", "Good option · +5 pts"),
            reason = trSync(
                "Transparencia radical, sin rastreadores en la app, auditorías anuales públicas y soporte WireGuard.",
                "Radical transparency, zero in-app trackers, public annual audits, and WireGuard support."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=net.ivpn.client",
            storeLabel = "Play Store"
        )
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "En redes Wi-Fi públicas (cafeterías, aeropuertos, hoteles) o redes compartidas, un atacante en la misma red puede interceptar metadatos, rastrear tu tráfico o ejecutar ataques de intermediario (MitM). Un túnel VPN cifra toda tu conexión antes de salir del teléfono.",
            "On public Wi-Fi (cafés, airports, hotels) or shared networks, an attacker on the same network can intercept metadata, track your traffic, or launch man-in-the-middle (MitM) attacks. A VPN tunnel encrypts your entire connection before it leaves your phone."
        ),
        whatWeCheck = trSync(
            "Centinela inspecciona localmente las capacidades de red activas (NetworkCapabilities.TRANSPORT_VPN) para comprobar si tu tráfico sale protegido por un túnel cifrado.",
            "Centinela inspects active network capabilities locally (NetworkCapabilities.TRANSPORT_VPN) to check whether your traffic leaves protected by an encrypted tunnel."
        ),
        stepByStepFix = listOf(
            trSync(
                "Instala un proveedor VPN auditado y con política verificada de cero registros (ej. Proton VPN, Mullvad o tu propio servidor WireGuard).",
                "Install an audited VPN provider with a verified zero-logs policy (e.g. Proton VPN, Mullvad, or your own WireGuard server)."
            ),
            trSync(
                "Pulsa 'Ajustes de VPN' para verificar el perfil configurado.",
                "Tap 'VPN Settings' to verify the configured profile."
            ),
            trSync(
                "Activa las opciones 'VPN siempre activa' y 'Bloquear conexiones sin VPN' cuando te conectes a redes Wi-Fi públicas.",
                "Enable 'Always-on VPN' and 'Block connections without VPN' when connecting to public Wi-Fi networks."
            )
        ),
        securityScale = listOf(
            trSync(
                "Wi-Fi público sin VPN (Alto riesgo)",
                "Public Wi-Fi without VPN (High risk)"
            ) to trSync(
                "Tu tráfico y patrones de conexión quedan expuestos al administrador del router o a atacantes en la misma red local.",
                "Your traffic and connection patterns are exposed to the router administrator or attackers on the same local network."
            ),
            trSync(
                "Datos móviles o Wi-Fi doméstico WPA2/WPA3 (Riesgo moderado)",
                "Mobile data or home WPA2/WPA3 Wi-Fi (Moderate risk)"
            ) to trSync(
                "Más seguro que un Wi-Fi abierto, aunque tu proveedor de internet sigue viendo qué servidores visitas y tu IP real.",
                "Safer than open Wi-Fi, though your ISP can still see which servers you visit and your real IP address."
            ),
            trSync(
                "Túnel VPN auditado / WireGuard (Máxima protección en tránsito)",
                "Audited VPN tunnel / WireGuard (Maximum protection in transit)"
            ) to trSync(
                "Cifra todo el tráfico del dispositivo de extremo a extremo hasta el servidor VPN y oculta tu dirección IP real.",
                "Encrypts all device traffic end-to-end to the VPN server and hides your real IP address."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, buildBaseOptions())
        val education = buildEducation()
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val maxPts = 6

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val capabilities = activeNetwork?.let { cm.getNetworkCapabilities(it) }

        if (capabilities == null) {
            return SecurityCheck(
                id = checkId,
                title = trSync("Cifrado en Tránsito (VPN)", "Encryption in Transit (VPN)"),
                shortDescription = trSync(
                    "Sin conexión de red activa para auditar.",
                    "No active network connection to audit."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "No hay una red activa en este momento. Conéctate a Wi-Fi o datos móviles para verificar si existe un túnel VPN activo.",
                    "There is no active network right now. Connect to Wi-Fi or mobile data to verify whether a VPN tunnel is active."
                ),
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = 0,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_VPN_SETTINGS,
                    label = trSync("Ajustes de VPN", "VPN Settings")
                ),
                education = education,
                recommendedApps = evaluated
            )
        }

        val hasVpn = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val isOnWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

        return if (hasVpn) {
            val earned = bestInstalled?.points ?: 4
            val appNoteEs = bestInstalled?.let { " con ${it.name}" } ?: ""
            val appNoteEn = bestInstalled?.let { " with ${it.name}" } ?: ""
            SecurityCheck(
                id = checkId,
                title = trSync("Cifrado en Tránsito (VPN)", "Encryption in Transit (VPN)"),
                shortDescription = trSync(
                    "Túnel VPN cifrado activo$appNoteEs (+$earned/$maxPts pts).",
                    "Active encrypted VPN tunnel$appNoteEn (+$earned/$maxPts pts)."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "El tráfico de red sale a través de un túnel VPN activo$appNoteEs (+$earned/$maxPts pts), protegiendo tu conexión frente a redes no confiables.",
                    "Network traffic leaves through an active VPN tunnel$appNoteEn (+$earned/$maxPts pts), protecting your connection on untrusted networks."
                ),
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = earned,
                remedyAction = RemedyAction.None,
                education = education,
                recommendedApps = evaluated
            )
        } else {
            val partial = if (bestInstalled != null) 2 else 0
            val contextNote = when {
                bestInstalled != null -> trSync(
                    "Tienes instalada ${bestInstalled.name} (+$partial/$maxPts pts por preparación), pero el túnel VPN está apagado en este momento. Enciéndelo en Ajustes para alcanzar +${bestInstalled.points} pts.",
                    "You have ${bestInstalled.name} installed (+$partial/$maxPts pts for readiness), but the VPN tunnel is currently off. Turn it on in Settings to reach +${bestInstalled.points} pts."
                )
                isOnWifi -> trSync(
                    "Estás conectado por Wi-Fi sin túnel VPN activo. En redes ajenas o públicas esto expone tu tráfico local.",
                    "You are connected to Wi-Fi without an active VPN tunnel. On public or shared networks this exposes your local traffic."
                )
                else -> trSync(
                    "No se detectó un túnel VPN activo ni una VPN auditada instalada. Configurar Mullvad (+6 pts), Proton VPN (+5 pts) o IVPN (+5 pts) blinda tu tráfico.",
                    "No active VPN tunnel or audited VPN app was detected. Setting up Mullvad (+6 pts), Proton VPN (+5 pts), or IVPN (+5 pts) shields your traffic."
                )
            }
            SecurityCheck(
                id = checkId,
                title = trSync("Cifrado en Tránsito (VPN)", "Encryption in Transit (VPN)"),
                shortDescription = if (bestInstalled != null) {
                    trSync(
                        "${bestInstalled.name} instalada pero apagada (+$partial/$maxPts pts).",
                        "${bestInstalled.name} installed but turned off (+$partial/$maxPts pts)."
                    )
                } else {
                    trSync(
                        "Sin túnel VPN activo (0/$maxPts pts).",
                        "No active VPN tunnel (0/$maxPts pts)."
                    )
                },
                status = CheckStatus.WARNING,
                technicalDetails = contextNote,
                category = CheckCategory.NETWORK_TUNNEL,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = partial,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_VPN_SETTINGS,
                    label = trSync("Ajustes de VPN", "VPN Settings"),
                    fallbackActions = listOf(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                ),
                education = education,
                recommendedApps = evaluated
            )
        }
    }
}
