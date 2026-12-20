package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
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
 * Diagnóstico (Nivel Gran Búho): Supervisión de Servicios de Accesibilidad (Anti-Spyware)
 * Componente SDK: Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
 */
class AccessibilityGuardAuditor : SecurityAuditor {
    override val checkId: String = "accessibility_guard"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Los servicios de accesibilidad pueden leer todo lo que aparece en pantalla (incluidas contraseñas, códigos 2FA y chats cifrados) y simular toques. Los troyanos bancarios y el stalkerware más sofisticados abusan de este permiso.",
            "Accessibility services can read everything shown on screen (including passwords, 2FA codes, and encrypted chats) and simulate taps. The most sophisticated banking trojans and stalkerware abuse this permission."
        ),
        whatWeCheck = trSync(
            "Centinela lee Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES para detectar qué servicios de accesibilidad están activos y ayudarte a confirmar que los reconoces.",
            "Centinela reads Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES to detect which accessibility services are enabled and help you confirm you recognize them."
        ),
        stepByStepFix = listOf(
            trSync(
                "Pulsa 'Revisar Accesibilidad' para abrir el menú de Accesibilidad de Android.",
                "Tap 'Review Accessibility' to open Android's Accessibility menu."
            ),
            trSync(
                "Entra en 'Apps instaladas' o 'Servicios descargados'.",
                "Open 'Installed apps' or 'Downloaded services'."
            ),
            trSync(
                "Desactiva cualquier servicio que no reconozcas o que no sea estrictamente necesario (como gestores de contraseñas o ayudas visuales legítimas).",
                "Turn off any service you don't recognize or that isn't strictly necessary (beyond password managers or legitimate visual aids)."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val education = buildEducation()
        val raw = try {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
        } catch (_: Exception) {
            null
        }

        val services = raw
            ?.split(":")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        if (services.isEmpty()) {
            return SecurityCheck(
                id = checkId,
                title = trSync("Servicios de Accesibilidad", "Accessibility Services"),
                shortDescription = trSync(
                    "Sin servicios de accesibilidad activos.",
                    "No active accessibility services."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "No hay servicios de accesibilidad activos leyendo tu pantalla ni interceptando toques.",
                    "No accessibility services are currently reading your screen or intercepting taps."
                ),
                category = CheckCategory.ACCESSIBILITY_GUARD,
                rank = UserRank.GRAN_BUHO,
                pointsWeight = 8,
                remedyAction = RemedyAction.None,
                education = education
            )
        }

        val pm = context.packageManager
        val labels = services.map { entry ->
            val pkg = ComponentName.unflattenFromString(entry)?.packageName ?: entry
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                pkg
            }
        }.distinct()

        return SecurityCheck(
            id = checkId,
            title = trSync("Servicios de Accesibilidad", "Accessibility Services"),
            shortDescription = trSync(
                "${labels.size} servicio(s) con lectura de pantalla activo(s).",
                "${labels.size} active screen-reading service(s)."
            ),
            status = CheckStatus.WARNING,
            technicalDetails = trSync(
                "Verifica que reconoces y necesitas cada servicio de accesibilidad activo:\n• ${labels.joinToString("\n• ")}",
                "Verify that you recognize and need every active accessibility service:\n• ${labels.joinToString("\n• ")}"
            ),
            category = CheckCategory.ACCESSIBILITY_GUARD,
            rank = UserRank.GRAN_BUHO,
            pointsWeight = 8,
            remedyAction = RemedyAction.OpenSettings(
                intentAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
                label = trSync("Revisar Accesibilidad", "Review Accessibility")
            ),
            education = education
        )
    }
}
