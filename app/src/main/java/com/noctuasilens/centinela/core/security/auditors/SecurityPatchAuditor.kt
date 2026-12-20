package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Diagnóstico: Parches de Seguridad
 * Componente SDK: Build.VERSION.SECURITY_PATCH
 * Criterio: Comprueba que la fecha del parche no supere los 90 días de antigüedad.
 */
class SecurityPatchAuditor : SecurityAuditor {
    override val checkId: String = "security_patch"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Cada mes se corrigen vulnerabilidades críticas en Android (Bluetooth, Wi-Fi, procesador multimedia y kernel). Mantener el parche reciente reduce drásticamente el riesgo de ataques remotos.",
            "Every month, critical Android vulnerabilities are patched (Bluetooth, Wi-Fi, media framework, and kernel). Keeping your patch current dramatically reduces the risk of remote attacks."
        ),
        whatWeCheck = trSync(
            "Centinela compara Build.VERSION.SECURITY_PATCH contra la fecha actual del sistema usando un umbral máximo recomendado de 90 días.",
            "Centinela compares Build.VERSION.SECURITY_PATCH against the current system date using a recommended maximum threshold of 90 days."
        ),
        stepByStepFix = listOf(
            trSync(
                "Abre Ajustes del dispositivo y ve a Actualización de software / Sistema.",
                "Open device Settings and go to Software update / System."
            ),
            trSync(
                "Pulsa en Buscar actualizaciones e instala las pendientes.",
                "Tap Check for updates and install any pending ones."
            ),
            trSync(
                "Revisa también Actualización del sistema de Google Play dentro de Seguridad y privacidad.",
                "Also check Google Play system update under Security & privacy."
            ),
            trSync(
                "Si tu fabricante dejó de dar soporte al modelo, extrema la higiene en permisos y origen de apps.",
                "If your manufacturer no longer supports this model, be extra cautious with app permissions and sources."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val patchString = Build.VERSION.SECURITY_PATCH

        if (patchString.isNullOrBlank()) {
            return SecurityCheck(
                id = checkId,
                title = trSync("Parches de Seguridad", "Security Patches"),
                shortDescription = trSync("No se pudo leer la fecha del parche.", "Could not read patch date."),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "El fabricante del dispositivo no reportó una fecha de parche estándar en Build.VERSION.SECURITY_PATCH.",
                    "The device manufacturer did not report a standard patch date in Build.VERSION.SECURITY_PATCH."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.POLLUELO,
                pointsWeight = 6,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = trSync("Ajustes del Dispositivo", "Device Settings")
                ),
                education = buildEducation()
            )
        }

        return try {
            val patchDate = LocalDate.parse(patchString, DateTimeFormatter.ISO_LOCAL_DATE)
            val today = LocalDate.now()
            val daysDiff = ChronoUnit.DAYS.between(patchDate, today)

            when {
                daysDiff < 0 -> SecurityCheck(
                    id = checkId,
                    title = trSync("Parches de Seguridad", "Security Patches"),
                    shortDescription = trSync(
                        "Parche reportado: $patchString (revisa la fecha del sistema).",
                        "Reported patch: $patchString (check system date)."
                    ),
                    status = CheckStatus.WARNING,
                    technicalDetails = trSync(
                        "La fecha actual del reloj del dispositivo es anterior al parche ($patchString), lo que puede afectar certificados y verificaciones.",
                        "The current device clock date is earlier than the patch ($patchString), which can affect certificates and verifications."
                    ),
                    category = CheckCategory.SYSTEM_INTEGRITY,
                    rank = UserRank.POLLUELO,
                    pointsWeight = 6,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_DATE_SETTINGS,
                        label = trSync("Revisar Fecha y Hora", "Check Date & Time")
                    ),
                    education = buildEducation()
                )

                daysDiff <= 90 -> SecurityCheck(
                    id = checkId,
                    title = trSync("Parches de Seguridad", "Security Patches"),
                    shortDescription = trSync(
                        "Nivel de parche reciente ($patchString).",
                        "Recent patch level ($patchString)."
                    ),
                    status = CheckStatus.SECURE,
                    technicalDetails = trSync(
                        "Tu dispositivo cuenta con actualizaciones de seguridad recientes (hace $daysDiff días), protegiéndote contra vulnerabilidades CVE conocidas.",
                        "Your device has recent security updates ($daysDiff days old), protecting you against known CVE vulnerabilities."
                    ),
                    category = CheckCategory.SYSTEM_INTEGRITY,
                    rank = UserRank.POLLUELO,
                    pointsWeight = 6,
                    remedyAction = RemedyAction.None,
                    education = buildEducation()
                )

                else -> SecurityCheck(
                    id = checkId,
                    title = trSync("Parches de Seguridad", "Security Patches"),
                    shortDescription = trSync(
                        "Parche desactualizado ($daysDiff días de antigüedad).",
                        "Outdated patch ($daysDiff days old)."
                    ),
                    status = CheckStatus.WARNING,
                    technicalDetails = trSync(
                        "La última actualización de seguridad data del $patchString. Dispositivos sin parches recientes pueden ser vulnerables a exploits documentados.",
                        "The latest security update is from $patchString. Devices without recent patches may be vulnerable to documented exploits."
                    ),
                    category = CheckCategory.SYSTEM_INTEGRITY,
                    rank = UserRank.POLLUELO,
                    pointsWeight = 6,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                        label = trSync("Buscar Actualizaciones", "Check for Updates")
                    ),
                    education = buildEducation()
                )
            }
        } catch (_: Exception) {
            SecurityCheck(
                id = checkId,
                title = trSync("Parches de Seguridad", "Security Patches"),
                shortDescription = trSync(
                    "Parche reportado: $patchString",
                    "Reported patch: $patchString"
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "Formato de fecha no reconocido para el parche de seguridad.",
                    "Unrecognized date format for the security patch."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.POLLUELO,
                pointsWeight = 6,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
        }
    }
}
