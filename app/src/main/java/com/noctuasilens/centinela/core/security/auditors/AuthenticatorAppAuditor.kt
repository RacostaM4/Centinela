package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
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
 * Diagnóstico (Nivel Vigilante): Autenticación en Dos Pasos sin SMS (App TOTP / 2FA)
 * Evalúa la app 2FA instalada con puntuación escalonada según transparencia y cifrado de bóveda.
 */
class AuthenticatorAppAuditor : SecurityAuditor {
    override val checkId: String = "authenticator_2fa"

    private fun buildBaseOptions(): List<RecommendedAppOption> = listOf(
        RecommendedAppOption(
            name = trSync("Pulso (Noctua Security)", "Pulso (Noctua Security)"),
            packageNames = listOf("com.noctuasilens.autenticador"),
            points = 9,
            tierLabel = trSync("Oficial Noctua · +9 pts", "Noctua Official · +9 pts"),
            reason = trSync(
                "Autenticador 2FA oficial de Noctua: 100% offline sin permiso INTERNET, bóveda cifrada AES-256-GCM, TOTP/HOTP y portapapeles con auto-limpieza.",
                "Official Noctua 2FA authenticator: 100% offline with zero INTERNET permission, AES-256-GCM encrypted vault, TOTP/HOTP, and auto-clearing clipboard."
            ),
            storeUrl = "https://github.com/RacostaM4/Pulso",
            storeLabel = "GitHub"
        ),
        RecommendedAppOption(
            name = "Aegis Authenticator",
            packageNames = listOf("com.beemdevelopment.aegis"),
            points = 9,
            tierLabel = trSync("Recomendada Noctua · +9 pts", "Noctua Recommended · +9 pts"),
            reason = trSync(
                "100% código abierto, bóveda cifrada localmente con contraseña o biometría, respaldos exportables y cero rastreadores.",
                "100% open source, locally encrypted vault with password or biometrics, exportable backups, and zero trackers."
            ),
            storeUrl = "https://f-droid.org/packages/com.beemdevelopment.aegis/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "Ente Auth",
            packageNames = listOf("io.ente.auth"),
            points = 8,
            tierLabel = trSync("Muy recomendada · +8 pts", "Highly recommended · +8 pts"),
            reason = trSync(
                "Código abierto con cifrado de extremo a extremo y sincronización opcional multidispositivo.",
                "Open source with end-to-end encryption and optional cross-device sync."
            ),
            storeUrl = "https://f-droid.org/packages/io.ente.auth/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "2FAS Auth",
            packageNames = listOf("com.twofasapp"),
            points = 7,
            tierLabel = trSync("Buena opción · +7 pts", "Good option · +7 pts"),
            reason = trSync(
                "Código abierto, sin cuentas obligatorias y respaldos cifrados sencillos para principiantes.",
                "Open source, no mandatory accounts, and easy encrypted backups for beginners."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=com.twofasapp",
            storeLabel = "Play Store"
        )
    )

    private val otherAuthenticators = mapOf(
        "com.bitwarden.authenticator" to "Bitwarden Authenticator",
        "com.x8bit.bitwarden" to "Bitwarden",
        "proton.android.authenticator" to "Proton Authenticator",
        "proton.android.pass" to "Proton Pass",
        "com.yubico.yubioath" to "Yubico Authenticator",
        "com.kunzisoft.keepass.free" to "KeePassDX",
        "com.kunzisoft.keepass.libre" to "KeePassDX",
        "com.google.android.apps.authenticator2" to "Google Authenticator",
        "com.azure.authenticator" to "Microsoft Authenticator",
        "com.authy.authy" to "Authy"
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Los códigos de verificación enviados por SMS pueden ser interceptados mediante robo de línea (SIM Swapping), ingeniería social a tu operadora o malware con permiso de lectura de SMS. Usar una app autenticadora TOTP protege tus cuentas incluso si roban tu contraseña.",
            "Verification codes sent via SMS can be intercepted through SIM swapping, social engineering against your carrier, or malware with SMS read permissions. Using a TOTP authenticator app protects your accounts even if your password is stolen."
        ),
        whatWeCheck = trSync(
            "Centinela verifica localmente mediante PackageManager si tienes instalada una aplicación autenticadora 2FA dedicada para reemplazar los códigos por SMS.",
            "Centinela checks locally via PackageManager whether you have a dedicated 2FA authenticator app installed to replace SMS codes."
        ),
        stepByStepFix = listOf(
            trSync(
                "Instala una app autenticadora 2FA de código abierto y confiable (recomendadas: Pulso de Noctua, Aegis Authenticator, Ente Auth o 2FAS Auth).",
                "Install a trusted open-source 2FA authenticator app (recommended: Noctua Pulso, Aegis Authenticator, Ente Auth, or 2FAS Auth)."
            ),
            trSync(
                "Entra a la configuración de seguridad de tus cuentas críticas (correo principal, bancos, redes sociales, GitHub).",
                "Open the security settings of your critical accounts (primary email, banks, social media, GitHub)."
            ),
            trSync(
                "Cambia la verificación en dos pasos de 'SMS' a 'Aplicación de autenticación (TOTP)'.",
                "Switch two-factor authentication from 'SMS' to 'Authenticator app (TOTP)'."
            ),
            trSync(
                "Guarda tus códigos de recuperación y un respaldo cifrado de tu bóveda 2FA fuera del teléfono (regla 3-2-1).",
                "Store your recovery codes and an encrypted backup of your 2FA vault off your phone (3-2-1 rule)."
            )
        ),
        securityScale = listOf(
            trSync(
                "Sin segundo factor (Alto riesgo)",
                "No second factor (High risk)"
            ) to trSync(
                "Si tu contraseña se filtra o es adivinada, el atacante entra directamente a tu cuenta.",
                "If your password is leaked or guessed, an attacker gets straight into your account."
            ),
            trSync(
                "2FA por SMS (Riesgo moderado)",
                "SMS 2FA (Moderate risk)"
            ) to trSync(
                "Mejor que nada, pero vulnerable a SIM Swapping, clonación de línea y lectura de mensajes en pantalla bloqueada.",
                "Better than nothing, but vulnerable to SIM swapping, line cloning, and lock screen message snooping."
            ),
            trSync(
                "App autenticadora TOTP (Alta seguridad)",
                "TOTP authenticator app (High security)"
            ) to trSync(
                "Genera códigos temporales sin depender de tu operadora telefónica ni de la red SMS.",
                "Generates temporary codes without relying on your mobile carrier or the SMS network."
            ),
            trSync(
                "Llave de seguridad física FIDO2 / Passkey (Máxima seguridad)",
                "Physical FIDO2 security key / Passkey (Maximum security)"
            ) to trSync(
                "Protege incluso contra sitios de phishing avanzados, ya que valida criptográficamente el dominio real.",
                "Protects even against advanced phishing sites by cryptographically validating the real domain."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, buildBaseOptions())
        val education = buildEducation()
        val bestRecommended = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val otherInstalled = otherAuthenticators
            .filterKeys { pkg -> InstalledAppScanner.isPackageInstalled(context, pkg) }
            .values
            .distinct()

        val maxPts = 9

        return when {
            bestRecommended != null -> {
                SecurityCheck(
                    id = checkId,
                    title = trSync("2FA sin SMS", "SMS-free 2FA"),
                    shortDescription = trSync(
                        "Autenticador detectado (${bestRecommended.name} · +${bestRecommended.points} pts).",
                        "Authenticator detected (${bestRecommended.name} · +${bestRecommended.points} pts)."
                    ),
                    status = CheckStatus.SECURE,
                    technicalDetails = trSync(
                        "Se detectó ${bestRecommended.name} (+${bestRecommended.points}/$maxPts pts). Recuerda guardar un respaldo cifrado de tus códigos de recuperación.",
                        "${bestRecommended.name} was detected (+${bestRecommended.points}/$maxPts pts). Remember to store an encrypted backup of your recovery codes."
                    ),
                    category = CheckCategory.TWO_FACTOR_AUTH,
                    rank = UserRank.VIGILANTE,
                    pointsWeight = maxPts,
                    earnedPoints = bestRecommended.points,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
            otherInstalled.isNotEmpty() -> {
                val partialPts = 5
                SecurityCheck(
                    id = checkId,
                    title = trSync("2FA sin SMS", "SMS-free 2FA"),
                    shortDescription = trSync(
                        "Autenticador detectado (${otherInstalled.first()} · +$partialPts pts).",
                        "Authenticator detected (${otherInstalled.first()} · +$partialPts pts)."
                    ),
                    status = CheckStatus.SECURE,
                    technicalDetails = trSync(
                        "Se detectó ${otherInstalled.joinToString(", ")} (+$partialPts/$maxPts pts). Para máxima privacidad, bóveda cifrada local y respaldos exportables, te recomendamos Aegis (+9 pts), Ente Auth (+8 pts) o 2FAS (+7 pts).",
                        "${otherInstalled.joinToString(", ")} detected (+$partialPts/$maxPts pts). For maximum privacy, a locally encrypted vault, and exportable backups, we recommend Aegis (+9 pts), Ente Auth (+8 pts), or 2FAS (+7 pts)."
                    ),
                    category = CheckCategory.TWO_FACTOR_AUTH,
                    rank = UserRank.VIGILANTE,
                    pointsWeight = maxPts,
                    earnedPoints = partialPts,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
            else -> {
                SecurityCheck(
                    id = checkId,
                    title = trSync("2FA sin SMS", "SMS-free 2FA"),
                    shortDescription = trSync(
                        "No se detectó app autenticadora 2FA (0/$maxPts pts).",
                        "No 2FA authenticator app detected (0/$maxPts pts)."
                    ),
                    status = CheckStatus.WARNING,
                    technicalDetails = trSync(
                        "No se encontró ninguna app autenticadora TOTP reconocida. Depender solo de códigos por SMS te expone a ataques de SIM Swapping.",
                        "No recognized TOTP authenticator app was found. Relying solely on SMS codes exposes you to SIM swapping attacks."
                    ),
                    category = CheckCategory.TWO_FACTOR_AUTH,
                    rank = UserRank.VIGILANTE,
                    pointsWeight = maxPts,
                    earnedPoints = 0,
                    remedyAction = RemedyAction.None,
                    education = education,
                    recommendedApps = evaluated
                )
            }
        }
    }
}
