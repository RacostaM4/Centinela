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
 * Diagnóstico (Nivel Centinela): Privacidad de Notificaciones en Pantalla Bloqueada
 * Componente SDK: Settings.Secure ("lock_screen_allow_private_notifications" / "lock_screen_show_notifications")
 */
class LockscreenPrivacyAuditor : SecurityAuditor {
    override val checkId: String = "lockscreen_privacy"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Incluso con una contraseña alfanumérica larga, si las notificaciones muestran su contenido completo en la pantalla bloqueada, cualquiera que tome tu teléfono unos segundos puede leer códigos de verificación, mensajes bancarios o enlaces de recuperación sin desbloquearlo.",
            "Even with a long alphanumeric password, if notifications display their full content on the lock screen, anyone who picks up your phone for a few seconds can read verification codes, bank alerts, or recovery links without unlocking it."
        ),
        whatWeCheck = trSync(
            "Centinela consulta Settings.Secure para confirmar si Android oculta el contenido sensible de las notificaciones cuando el dispositivo está bloqueado.",
            "Centinela queries Settings.Secure to verify whether Android hides sensitive notification content while the device is locked."
        ),
        stepByStepFix = listOf(
            trSync(
                "Pulsa el botón para abrir 'Notificaciones y barra de estado' (o entra desde Configuración → Notificaciones).",
                "Tap the button to open 'Notifications & status bar' (or go to Settings → Notifications)."
            ),
            trSync(
                "Toca en 'Pantalla de bloqueo' → 'Mostrar notificaciones en la pantalla de bloqueo'.",
                "Tap 'Lock screen' → 'Notifications on lock screen'."
            ),
            trSync(
                "Selecciona 'Ocultar contenido sensible' o 'No mostrar notificaciones'.",
                "Select 'Hide sensitive content' or 'Don't show notifications'."
            ),
            trSync(
                "Regresa a Centinela para confirmar que la protección quedó activa.",
                "Return to Centinela to confirm the protection is active."
            )
        ),
        securityScale = listOf(
            trSync(
                "Mostrar todo el contenido bloqueado (Riesgo alto)",
                "Show all content on lock screen (High risk)"
            ) to trSync(
                "Expone códigos 2FA, chats privados y alertas bancarias a cualquiera que mire la pantalla.",
                "Exposes 2FA codes, private chats, and bank alerts to anyone glancing at your screen."
            ),
            trSync(
                "Ocultar contenido sensible (Recomendado)",
                "Hide sensitive content (Recommended)"
            ) to trSync(
                "Muestra que llegó una notificación pero exige desbloquear el equipo para leer el mensaje.",
                "Shows that a notification arrived but requires unlocking the device to read the message."
            ),
            trSync(
                "No mostrar notificaciones en bloqueo (Máxima privacidad)",
                "Don't show notifications on lock screen (Maximum privacy)"
            ) to trSync(
                "Oculta incluso qué aplicaciones te envían avisos mientras el teléfono está bloqueado.",
                "Hides even which apps are sending you alerts while the phone is locked."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val education = buildEducation()
        val showNotifications = try {
            Settings.Secure.getInt(context.contentResolver, "lock_screen_show_notifications", 1) == 1
        } catch (_: Exception) {
            true
        }

        val allowPrivate = try {
            Settings.Secure.getInt(context.contentResolver, "lock_screen_allow_private_notifications", 1) == 1
        } catch (_: Exception) {
            true
        }

        return if (!showNotifications || !allowPrivate) {
            val detail = if (!showNotifications) {
                trSync(
                    "Las notificaciones están ocultas por completo en la pantalla de bloqueo.",
                    "Notifications are completely hidden on the lock screen."
                )
            } else {
                trSync(
                    "El contenido sensible de tus notificaciones permanece oculto hasta que desbloqueas el dispositivo.",
                    "Sensitive content in your notifications stays hidden until you unlock the device."
                )
            }
            SecurityCheck(
                id = checkId,
                title = trSync("Privacidad en Pantalla Bloqueada", "Lock Screen Privacy"),
                shortDescription = trSync(
                    "Contenido sensible protegido en bloqueo.",
                    "Sensitive content protected when locked."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = detail,
                category = CheckCategory.LOCKSCREEN_PRIVACY,
                rank = UserRank.CENTINELA,
                pointsWeight = 6,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = trSync("Privacidad en Pantalla Bloqueada", "Lock Screen Privacy"),
                shortDescription = trSync(
                    "Notificaciones visibles sin desbloquear el equipo.",
                    "Notifications visible without unlocking the device."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Tus notificaciones muestran contenido privado en la pantalla bloqueada. Ruta habitual: Configuración → Notificaciones y barra de estado → Pantalla de bloqueo.",
                    "Your notifications display private content on the lock screen. Usual path: Settings → Notifications & status bar → Lock screen."
                ),
                category = CheckCategory.LOCKSCREEN_PRIVACY,
                rank = UserRank.CENTINELA,
                pointsWeight = 6,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = "android.settings.NOTIFICATION_SETTINGS",
                    label = trSync("Abrir Notificaciones", "Open Notifications"),
                    fallbackActions = listOf(
                        "android.settings.ALL_APPS_NOTIFICATION_SETTINGS",
                        Settings.ACTION_SOUND_SETTINGS
                    )
                ),
                education = education
            )
        }
    }
}
