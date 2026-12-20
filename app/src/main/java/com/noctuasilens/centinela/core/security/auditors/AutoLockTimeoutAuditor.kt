package com.noctuasilens.centinela.core.security.auditors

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
 * Diagnóstico (Nivel Polluelo): Tiempo de Bloqueo Automático de Pantalla
 * Componente SDK: Settings.System.SCREEN_OFF_TIMEOUT
 * Criterio: Higiene física básica — tiempo de espera <= 60 segundos para evitar sesiones abiertas por descuido.
 */
class AutoLockTimeoutAuditor : SecurityAuditor {
    override val checkId: String = "auto_lock_timeout"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Si dejas tu teléfono sobre una mesa con un tiempo de apagado de 5 o 10 minutos, cualquiera puede tomarlo desbloqueado y acceder a tus apps sin necesidad de conocer tu contraseña.",
            "If you leave your phone on a table with a 5- or 10-minute screen timeout, anyone can pick it up unlocked and access your apps without knowing your password."
        ),
        whatWeCheck = trSync(
            "Centinela consulta Settings.System.SCREEN_OFF_TIMEOUT para verificar que la pantalla se apague automáticamente en 60 segundos o menos.",
            "Centinela queries Settings.System.SCREEN_OFF_TIMEOUT to verify that the screen turns off automatically within 60 seconds or less."
        ),
        stepByStepFix = listOf(
            trSync(
                "Pulsa 'Ajustes de Pantalla'.",
                "Tap 'Display Settings'."
            ),
            trSync(
                "Entra en 'Tiempo de espera de la pantalla' (o Suspender).",
                "Go to 'Screen timeout' (or Sleep)."
            ),
            trSync(
                "Selecciona 30 segundos o 1 minuto como máximo.",
                "Select 30 seconds or 1 minute at most."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val timeoutMs = try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                60_000
            )
        } catch (_: Exception) {
            60_000
        }

        val seconds = (timeoutMs / 1000).coerceAtLeast(1)

        return if (timeoutMs in 1..60_000) {
            SecurityCheck(
                id = checkId,
                title = trSync("Bloqueo Automático", "Auto-Lock Timeout"),
                shortDescription = trSync(
                    "Tiempo de espera óptimo (${seconds}s).",
                    "Optimal timeout (${seconds}s)."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Tu pantalla se apaga automáticamente tras $seconds segundos de inactividad, reduciendo la ventana de exposición física.",
                    "Your screen turns off automatically after $seconds seconds of inactivity, reducing the physical exposure window."
                ),
                category = CheckCategory.SESSION_TIMEOUT,
                rank = UserRank.POLLUELO,
                pointsWeight = 4,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
        } else {
            val minutes = seconds / 60
            val readable = if (minutes >= 1) "$minutes min" else "${seconds}s"
            SecurityCheck(
                id = checkId,
                title = trSync("Bloqueo Automático", "Auto-Lock Timeout"),
                shortDescription = trSync(
                    "Tiempo de espera prolongado ($readable).",
                    "Long timeout ($readable)."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Tu pantalla permanece encendida $readable tras dejar de usarla. Se recomienda configurarla en 30 o 60 segundos.",
                    "Your screen stays on for $readable after you stop using it. Setting it to 30 or 60 seconds is recommended."
                ),
                category = CheckCategory.SESSION_TIMEOUT,
                rank = UserRank.POLLUELO,
                pointsWeight = 4,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DISPLAY_SETTINGS,
                    label = trSync("Ajustes de Pantalla", "Display Settings")
                ),
                education = buildEducation()
            )
        }
    }
}
