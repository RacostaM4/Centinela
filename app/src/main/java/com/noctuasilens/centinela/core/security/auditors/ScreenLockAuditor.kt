package com.noctuasilens.centinela.core.security.auditors

import android.app.KeyguardManager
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
 * Diagnóstico: Bloqueo de Pantalla
 * Componente SDK: KeyguardManager.isDeviceSecure
 * Criterio: Verifica presencia de PIN, patrón, contraseña o biometría activa.
 */
class ScreenLockAuditor : SecurityAuditor {
    override val checkId: String = "screen_lock"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Es la primera línea de defensa si pierdes o te roban el teléfono. Sin un bloqueo robusto, cualquiera con acceso físico puede entrar a tus cuentas bancarias, correos, fotos y códigos de verificación.",
            "It is the first line of defense if your phone is lost or stolen. Without a strong lock, anyone with physical access can open your banking apps, emails, photos, and verification codes."
        ),
        whatWeCheck = trSync(
            "Centinela consulta directamente KeyguardManager.isDeviceSecure para confirmar que existe un método de bloqueo respaldado por credencial criptográfica.",
            "Centinela directly queries KeyguardManager.isDeviceSecure to confirm that a lock method backed by a cryptographic credential is enabled."
        ),
        stepByStepFix = listOf(
            trSync(
                "Abre Ajustes de Seguridad en tu dispositivo.",
                "Open Security Settings on your device."
            ),
            trSync(
                "Entra en Bloqueo de pantalla.",
                "Go to Screen lock."
            ),
            trSync(
                "Elige Contraseña e introduce una clave alfanumérica de más de 8 caracteres (mayúsculas, minúsculas, números y símbolos).",
                "Choose Password and enter an alphanumeric passphrase longer than 8 characters (uppercase, lowercase, numbers, and symbols)."
            ),
            trSync(
                "Si activas biometría por comodidad, recuerda que en situaciones de riesgo puedes bloquearla temporalmente con el modo Bloqueo (Lockdown) desde el menú de apagado.",
                "If you enable biometrics for convenience, remember that in high-risk situations you can temporarily disable them using Lockdown mode from the power menu."
            )
        ),
        securityScale = listOf(
            trSync(
                "Patrón (Menor seguridad)",
                "Pattern (Lowest security)"
            ) to trSync(
                "El trazo puede deducirse con facilidad por el rastro o marcas de grasa que dejan los dedos sobre la pantalla, además de ser fácil de memorizar al observarlo.",
                "The swipe path can be easily guessed from smudges left on the screen and is easy to memorize by shoulder-surfing."
            ),
            trSync(
                "PIN numérico (Seguridad básica)",
                "Numeric PIN (Basic security)"
            ) to trSync(
                "Al estar limitado únicamente a números (habitualmente de 4 o 6 dígitos), ofrece un margen de combinaciones reducido. Además, usar dígitos repetidos (0000, 1111), secuencias (1234) o fechas de cumpleaños —fáciles de obtener mediante ingeniería social— vuelve el PIN tan predecible que equivale prácticamente a no tener bloqueo.",
                "Because it is limited to digits (usually 4 or 6), the combination space is small. Using repeated digits (0000, 1111), sequences (1234), or birthdays — easy to obtain via social engineering — makes a PIN so predictable it is nearly equivalent to no lock at all."
            ),
            trSync(
                "Biometría: huella o rostro (Conveniente, menor privacidad física)",
                "Biometrics: fingerprint or face (Convenient, lower physical privacy)"
            ) to trSync(
                "Resulta muy práctica en el uso diario, pero los rasgos biométricos no son información privada: ante un escenario de coacción física o requerimiento externo, tu dedo o tu rostro pueden usarse para desbloquear el equipo sin tu consentimiento activo.",
                "Very convenient day to day, but biometric traits are not secret: under physical coercion or external demand, your finger or face can be used to unlock the device without your active consent."
            ),
            trSync(
                "Contraseña alfanumérica larga (Máxima seguridad y privacidad)",
                "Long alphanumeric password (Maximum security and privacy)"
            ) to trSync(
                "Es la opción más sólida: más de 8 caracteres combinando mayúsculas, minúsculas, números y signos. Además, al ser un dato que solo reside en tu memoria, forma parte de tu privacidad y cuenta con mayor resguardo frente a requerimientos para revelar información personal.",
                "The strongest option: more than 8 characters combining uppercase, lowercase, numbers, and symbols. Because it resides solely in your memory, it remains private and offers stronger protection against demands to reveal personal information."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isSecure = keyguardManager?.isDeviceSecure == true

        return if (isSecure) {
            SecurityCheck(
                id = checkId,
                title = trSync("Bloqueo de Pantalla", "Screen Lock"),
                shortDescription = trSync(
                    "Protección física con PIN, patrón, clave o biometría.",
                    "Physical protection enabled with PIN, pattern, password, or biometrics."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "El dispositivo cuenta con un mecanismo de bloqueo criptográfico y autenticación activa.",
                    "The device has a cryptographic lock mechanism and active authentication."
                ),
                category = CheckCategory.PHYSICAL_DEVICE,
                rank = UserRank.POLLUELO,
                pointsWeight = 12,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = trSync("Bloqueo de Pantalla", "Screen Lock"),
                shortDescription = trSync("Sin bloqueo seguro activo.", "No secure screen lock enabled."),
                status = CheckStatus.DANGER,
                technicalDetails = trSync(
                    "Cualquier persona con acceso físico al dispositivo puede acceder a tus fotos, chats y aplicaciones.",
                    "Anyone with physical access to the device can access your photos, chats, and apps."
                ),
                category = CheckCategory.PHYSICAL_DEVICE,
                rank = UserRank.POLLUELO,
                pointsWeight = 12,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = trSync("Configurar Bloqueo", "Set Up Lock")
                ),
                education = buildEducation()
            )
        }
    }
}
