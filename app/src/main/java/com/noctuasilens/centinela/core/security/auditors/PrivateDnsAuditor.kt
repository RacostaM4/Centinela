package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.net.ConnectivityManager
import android.os.Build
import android.provider.Settings
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico (Nivel Aprendiz): DNS Privado (DNS-over-TLS)
 * Componente SDK: ConnectivityManager / LinkProperties.isPrivateDnsActive
 */
class PrivateDnsAuditor : SecurityAuditor {
    override val checkId: String = "private_dns"

    // ACTION_AIRPLANE_MODE_SETTINGS abre directamente "Conexiones / Más conexiones" en la mayoría de fabricantes
    private val dnsSettingsFallbacks = listOf(
        Settings.ACTION_WIRELESS_SETTINGS,
        Settings.ACTION_WIFI_SETTINGS
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Sin DNS cifrado, tu proveedor de internet o cualquier red Wi-Fi pública puede ver qué dominios visitas y manipular respuestas. Un DNS privado con filtrado bloquea rastreadores y sitios maliciosos antes de que carguen.",
            "Without encrypted DNS, your ISP or any public Wi-Fi network can see which domains you visit and tamper with responses. A filtering private DNS blocks trackers and malicious sites before they load."
        ),
        whatWeCheck = trSync(
            "Centinela inspecciona LinkProperties en la red activa para comprobar si DNS-over-TLS (DoT) está activo y si apunta a un servidor personalizado.",
            "Centinela inspects LinkProperties on the active network to check whether DNS-over-TLS (DoT) is active and whether it points to a custom server."
        ),
        stepByStepFix = listOf(
            trSync(
                "Pulsa el botón para abrir 'Más conexiones' (o entra en Ajustes → Red e Internet / Conexiones).",
                "Tap the button to open 'More connections' (or go to Settings → Network & internet / Connections)."
            ),
            trSync(
                "Toca en 'DNS privado' (donde aparecen Desactivado, Automático y Nombre de host del proveedor).",
                "Tap 'Private DNS' (where Off, Automatic, and Private DNS provider hostname appear)."
            ),
            trSync(
                "Selecciona 'Nombre de host del proveedor de DNS privado'.",
                "Select 'Private DNS provider hostname'."
            ),
            trSync(
                "Escribe un proveedor confiable con filtrado, por ejemplo: dns.quad9.net (seguridad), dns.adguard-dns.com (rastreadores) o security.cloudflare-dns.com.",
                "Enter a trusted filtering provider, such as: dns.quad9.net (security), dns.adguard-dns.com (trackers), or security.cloudflare-dns.com."
            ),
            trSync(
                "Pulsa Guardar.",
                "Tap Save."
            )
        ),
        securityScale = listOf(
            trSync(
                "DNS del ISP o red Wi-Fi (Sin cifrar)",
                "ISP or Wi-Fi DNS (Unencrypted)"
            ) to trSync(
                "Las consultas viajan en texto plano y quedan expuestas a monitoreo o bloqueo en redes públicas.",
                "Queries travel in plaintext and are exposed to monitoring or blocking on public networks."
            ),
            trSync(
                "DNS Privado en modo Automático (Cifrado básico)",
                "Private DNS in Automatic mode (Basic encryption)"
            ) to trSync(
                "Cifra la consulta si el servidor lo soporta, pero no garantiza filtrado contra rastreadores ni malware.",
                "Encrypts the query if supported by the server, but does not guarantee filtering against trackers or malware."
            ),
            trSync(
                "DNS Privado personalizado con filtrado (Recomendado)",
                "Custom filtering Private DNS (Recommended)"
            ) to trSync(
                "Fuerza cifrado DNS-over-TLS constante y bloquea dominios de rastreo, phishing y malware a nivel de sistema.",
                "Enforces constant DNS-over-TLS encryption and blocks tracking, phishing, and malware domains system-wide."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return SecurityCheck(
                id = checkId,
                title = trSync("DNS Privado", "Private DNS"),
                shortDescription = trSync(
                    "No disponible nativamente en Android 8.",
                    "Not natively available on Android 8."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "El soporte nativo de DNS Privado (DoT) se introdujo en Android 9 (API 28). En esta versión se recomienda usar una app VPN/DNS confiable.",
                    "Native Private DNS (DoT) support was introduced in Android 9 (API 28). On this version, using a trusted VPN/DNS app is recommended."
                ),
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
        }

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val linkProperties = activeNetwork?.let { cm.getLinkProperties(it) }

        if (linkProperties == null) {
            return SecurityCheck(
                id = checkId,
                title = trSync("DNS Privado", "Private DNS"),
                shortDescription = trSync(
                    "Sin conexión de red activa para verificar.",
                    "No active network connection to verify."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "Conéctate a Wi-Fi o datos móviles y vuelve a auditar para inspeccionar el estado del DNS Privado.",
                    "Connect to Wi-Fi or mobile data and re-run the audit to inspect Private DNS status."
                ),
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = trSync("Abrir Conexiones", "Open Connections"),
                    fallbackActions = dnsSettingsFallbacks
                ),
                education = buildEducation()
            )
        }

        val isActive = linkProperties.isPrivateDnsActive
        val serverName = linkProperties.privateDnsServerName

        return when {
            isActive && !serverName.isNullOrBlank() -> SecurityCheck(
                id = checkId,
                title = trSync("DNS Privado", "Private DNS"),
                shortDescription = trSync(
                    "Cifrado activo ($serverName).",
                    "Encryption active ($serverName)."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Las consultas DNS del dispositivo se cifran mediante DNS-over-TLS usando el proveedor configurado: $serverName.",
                    "Device DNS queries are encrypted with DNS-over-TLS using the configured provider: $serverName."
                ),
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )

            isActive -> SecurityCheck(
                id = checkId,
                title = trSync("DNS Privado", "Private DNS"),
                shortDescription = trSync(
                    "Modo automático activo (sin servidor de filtrado).",
                    "Automatic mode active (no filtering server)."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "El DNS Privado está en modo Automático. Configurar manualmente un proveedor con filtrado mejora la protección contra rastreadores y phishing.",
                    "Private DNS is in Automatic mode. Manually setting a filtering provider improves protection against trackers and phishing."
                ),
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = trSync("Configurar DNS Privado", "Configure Private DNS"),
                    fallbackActions = dnsSettingsFallbacks
                ),
                education = buildEducation()
            )

            else -> SecurityCheck(
                id = checkId,
                title = trSync("DNS Privado", "Private DNS"),
                shortDescription = trSync("DNS Privado desactivado.", "Private DNS disabled."),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Las resoluciones de nombres de dominio no están protegidas por DNS-over-TLS a nivel de sistema. Entra en Más conexiones → DNS privado para configurarlo.",
                    "Domain name lookups are not protected by system-wide DNS-over-TLS. Go to More connections → Private DNS to configure it."
                ),
                category = CheckCategory.NETWORK_PRIVACY,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = trSync("Activar DNS Privado", "Enable Private DNS"),
                    fallbackActions = dnsSettingsFallbacks
                ),
                education = buildEducation()
            )
        }
    }
}
