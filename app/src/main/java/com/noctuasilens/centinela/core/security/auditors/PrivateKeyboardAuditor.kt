package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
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
 * Diagnóstico: Teclado Privado sin Telemetría en la Nube
 * Evalúa si el método de entrada activo o instalado es un teclado offline auditado (HeliBoard, FUTO, AnySoftKeyboard).
 */
class PrivateKeyboardAuditor : SecurityAuditor {
    override val checkId: String = "private_keyboard"

    private fun buildBaseOptions(): List<RecommendedAppOption> = listOf(
        RecommendedAppOption(
            name = "HeliBoard",
            packageNames = listOf("org.dslul.openboard.inputmethod.latin", "helium314.keyboard"),
            points = 5,
            tierLabel = trSync("Recomendada Noctua · +5 pts", "Noctua Recommended · +5 pts"),
            reason = trSync(
                "Código abierto sin permiso de Internet: es técnicamente imposible que envíe lo que tecleas fuera del teléfono.",
                "Open source with no Internet permission: it is technically impossible for it to send what you type off your phone."
            ),
            storeUrl = "https://f-droid.org/packages/helium314.keyboard/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "FUTO Keyboard",
            packageNames = listOf("org.futo.inputmethod.latin.playstore", "org.futo.inputmethod.latin"),
            points = 5,
            tierLabel = trSync("Recomendada Noctua · +5 pts", "Noctua Recommended · +5 pts"),
            reason = trSync(
                "Teclado moderno con dictado por voz 100% offline, autocorrección local y cero conexión a servidores externos.",
                "Modern keyboard with 100% offline voice typing, local autocorrect, and zero connections to external servers."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=org.futo.inputmethod.latin.playstore",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "AnySoftKeyboard",
            packageNames = listOf("com.menny.android.anysoftkeyboard"),
            points = 3,
            tierLabel = trSync("Buena opción · +3 pts", "Good option · +3 pts"),
            reason = trSync(
                "Teclado veterano de código abierto con funcionamiento local y modo incógnito automático en campos sensibles.",
                "Mature open-source keyboard with local operation and automatic incognito mode in sensitive fields."
            ),
            storeUrl = "https://f-droid.org/packages/com.menny.android.anysoftkeyboard/",
            storeLabel = "F-Droid"
        )
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Todo lo que escribes —contraseñas, mensajes privados, búsquedas y datos bancarios— pasa primero por tu teclado. Los teclados comerciales conectados a la nube suelen recopilar telemetría y patrones de escritura.",
            "Everything you type — passwords, private messages, searches, and banking details — passes through your keyboard first. Commercial cloud-connected keyboards often collect telemetry and typing patterns."
        ),
        whatWeCheck = trSync(
            "Centinela consulta el teclado activo del sistema (DEFAULT_INPUT_METHOD) y verifica localmente si utilizas un teclado offline auditado.",
            "Centinela queries the active system keyboard (DEFAULT_INPUT_METHOD) and checks locally whether you use an audited offline keyboard."
        ),
        stepByStepFix = listOf(
            trSync(
                "Instala un teclado offline sin telemetría como HeliBoard (+5 pts), FUTO Keyboard (+5 pts) o AnySoftKeyboard (+3 pts).",
                "Install an offline keyboard without telemetry such as HeliBoard (+5 pts), FUTO Keyboard (+5 pts), or AnySoftKeyboard (+3 pts)."
            ),
            trSync(
                "Pulsa 'Configurar teclado' para habilitarlo en Idioma y entrada de texto.",
                "Tap 'Configure keyboard' to enable it under Languages & input."
            ),
            trSync(
                "Selecciónalo como teclado predeterminado del sistema.",
                "Select it as the system default keyboard."
            )
        ),
        securityScale = listOf(
            trSync(
                "Teclado en la nube con telemetría (0 pts)",
                "Cloud keyboard with telemetry (0 pts)"
            ) to trSync(
                "Gboard, SwiftKey o teclados OEM envían estadísticas de uso o predicciones a servidores externos.",
                "Gboard, SwiftKey, or OEM keyboards send usage statistics or predictions to external servers."
            ),
            trSync(
                "Teclado abierto offline básico: AnySoftKeyboard (+3 pts)",
                "Basic open offline keyboard: AnySoftKeyboard (+3 pts)"
            ) to trSync(
                "Código abierto y funcionamiento local sin aprendizaje en la nube.",
                "Open source and local operation without cloud learning."
            ),
            trSync(
                "Teclado sin permiso de Internet: HeliBoard o FUTO (+5 pts)",
                "No-Internet keyboard: HeliBoard or FUTO (+5 pts)"
            ) to trSync(
                "Aislamiento total de red; nada de lo que escribes puede salir de tu dispositivo.",
                "Complete network isolation; nothing you type can leave your device."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, buildBaseOptions())
        val activeImeRaw = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        } catch (_: Exception) {
            null
        }
        val activePackage = activeImeRaw?.let { ComponentName.unflattenFromString(it)?.packageName }

        val activeOption = evaluated.firstOrNull { opt ->
            activePackage != null && opt.packageNames.contains(activePackage)
        }
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }

        val maxPts = 5
        val earned = when {
            activeOption != null -> activeOption.points
            bestInstalled != null -> (bestInstalled.points - 1).coerceAtLeast(1)
            else -> 0
        }

        val status = if (activeOption != null) CheckStatus.SECURE else CheckStatus.WARNING

        val shortDesc = when {
            activeOption != null ->
                trSync(
                    "Teclado privado activo: ${activeOption.name} (+$earned pts).",
                    "Active private keyboard: ${activeOption.name} (+$earned pts)."
                )
            bestInstalled != null ->
                trSync(
                    "${bestInstalled.name} instalado, pero no está activo ($earned/$maxPts pts).",
                    "${bestInstalled.name} installed, but not active ($earned/$maxPts pts)."
                )
            else ->
                trSync(
                    "Teclado conectado a la nube o estándar activo (0/$maxPts pts).",
                    "Cloud-connected or standard keyboard active (0/$maxPts pts)."
                )
        }

        val techDetails = when {
            activeOption != null ->
                trSync(
                    "Estás escribiendo con ${activeOption.name} (+$earned/$maxPts pts), un teclado enfocado en privacidad sin envío de escritura a la nube.",
                    "You are typing with ${activeOption.name} (+$earned/$maxPts pts), a privacy-focused keyboard that does not send your typing to the cloud."
                )
            bestInstalled != null ->
                trSync(
                    "Tienes instalado ${bestInstalled.name}, pero el teclado activo actual es '$activePackage'. Actívalo en Ajustes de teclado para obtener los +${bestInstalled.points} pts completos.",
                    "${bestInstalled.name} is installed, but the currently active keyboard is '$activePackage'. Enable it in Keyboard Settings to earn the full +${bestInstalled.points} pts."
                )
            else -> {
                val pkgLabel = activePackage ?: trSync("predeterminado", "default")
                trSync(
                    "Tu teclado activo ($pkgLabel) no garantiza operación offline sin telemetría. Instala HeliBoard (+5 pts), FUTO Keyboard (+5 pts) o AnySoftKeyboard (+3 pts).",
                    "Your active keyboard ($pkgLabel) does not guarantee offline operation without telemetry. Install HeliBoard (+5 pts), FUTO Keyboard (+5 pts), or AnySoftKeyboard (+3 pts)."
                )
            }
        }

        val remedy = if (activeOption == null) {
            RemedyAction.OpenSettings(
                intentAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
                label = trSync("Configurar teclado", "Configure keyboard"),
                fallbackActions = listOf(Settings.ACTION_SETTINGS)
            )
        } else {
            RemedyAction.None
        }

        return SecurityCheck(
            id = checkId,
            title = trSync("Teclado Privado Offline", "Private Offline Keyboard"),
            shortDescription = shortDesc,
            status = status,
            technicalDetails = techDetails,
            category = CheckCategory.PRIVATE_KEYBOARD,
            rank = UserRank.APRENDIZ,
            pointsWeight = maxPts,
            earnedPoints = earned,
            remedyAction = remedy,
            education = buildEducation(),
            recommendedApps = evaluated
        )
    }
}
