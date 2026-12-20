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
 * Diagnóstico: Depuración USB (ADB)
 * Componente SDK: Settings.Global.ADB_ENABLED
 * Criterio: Retorna 0 (desactivado) para evitar accesos no autorizados por puerto físico.
 */
class AdbAuditor : SecurityAuditor {
    override val checkId: String = "adb_debugging"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "La depuración USB permite que una computadora envíe comandos avanzados, instale aplicaciones o extraiga información si conectas tu teléfono a un cable o estación pública comprometida.",
            "USB debugging allows a computer to send advanced commands, install apps, or extract information if you connect your phone to a compromised cable or public charging station."
        ),
        whatWeCheck = trSync(
            "Centinela lee Settings.Global.ADB_ENABLED para confirmar que la interfaz de depuración esté apagada (valor 0).",
            "Centinela reads Settings.Global.ADB_ENABLED to confirm that the debugging interface is disabled (value 0)."
        ),
        stepByStepFix = listOf(
            trSync(
                "Abre Opciones para desarrolladores.",
                "Open Developer options."
            ),
            trSync(
                "Busca la opción Depuración por USB y desactívala.",
                "Find USB debugging and turn it off."
            ),
            trSync(
                "Si no desarrollas apps en este teléfono, desactiva también el interruptor principal de Opciones para desarrolladores.",
                "If you do not develop apps on this phone, also turn off the main Developer options toggle."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val adbEnabled = try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.ADB_ENABLED,
                0
            ) == 1
        } catch (_: Exception) {
            false
        }

        return if (!adbEnabled) {
            SecurityCheck(
                id = checkId,
                title = trSync("Depuración USB (ADB)", "USB Debugging (ADB)"),
                shortDescription = trSync("Interfaz de depuración desactivada.", "Debugging interface disabled."),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "El puerto USB no expone una shell de comandos sin autorización, previniendo ataques de tipo Juice Jacking o extracción no supervisada.",
                    "The USB port does not expose an unauthorized command shell, preventing juice jacking or unsupervised data extraction."
                ),
                category = CheckCategory.DEVELOPMENT_INTERFACE,
                rank = UserRank.POLLUELO,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = trSync("Depuración USB (ADB)", "USB Debugging (ADB)"),
                shortDescription = trSync("Depuración USB activada.", "USB debugging enabled."),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Cualquier equipo al que conectes el dispositivo por cable podría ejecutar comandos, instalar apps o acceder a memoria si se autoriza la clave.",
                    "Any computer you connect this device to via cable could execute commands, install apps, or access storage if its key is authorized."
                ),
                category = CheckCategory.DEVELOPMENT_INTERFACE,
                rank = UserRank.POLLUELO,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
                    label = trSync("Opciones de Desarrollador", "Developer Options")
                ),
                education = buildEducation()
            )
        }
    }
}
