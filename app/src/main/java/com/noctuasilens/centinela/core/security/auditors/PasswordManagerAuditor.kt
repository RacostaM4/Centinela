package com.noctuasilens.centinela.core.security.auditors

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.autofill.AutofillManager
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
 * Diagnóstico (Nivel Aprendiz): Gestor y Generador de Contraseñas / Autocompletado
 * Componente SDK: AutofillManager + Settings.Secure ("autofill_service") + PackageManager
 */
class PasswordManagerAuditor : SecurityAuditor {
    override val checkId: String = "password_manager"

    private fun buildBaseOptions(): List<RecommendedAppOption> = listOf(
        RecommendedAppOption(
            name = trSync("Garras (Noctua Security)", "Garras (Noctua Security)"),
            packageNames = listOf("com.noctuasilens.claves"),
            points = 9,
            tierLabel = trSync("Oficial Noctua · +9 pts", "Noctua Official · +9 pts"),
            reason = trSync(
                "Gestor de contraseñas oficial de Noctua: 100% offline sin permiso INTERNET, cifrado AES-256-GCM, Autofill nativo anti-phishing y generador criptográfico.",
                "Official Noctua password manager: 100% offline with zero INTERNET permission, AES-256-GCM encryption, anti-phishing native Autofill, and cryptographic generator."
            ),
            storeUrl = "https://github.com/RacostaM4/Garras",
            storeLabel = "GitHub"
        ),
        RecommendedAppOption(
            name = trSync("KeePassDX (Bóveda Local)", "KeePassDX (Local Vault)"),
            packageNames = listOf(
                "com.kunzisoft.keepass.free",
                "com.kunzisoft.keepass.libre",
                "com.kunzisoft.keepass.pro"
            ),
            points = 9,
            tierLabel = trSync("Recomendada Noctua · +9 pts", "Noctua Recommended · +9 pts"),
            reason = trSync(
                "Bóveda 100% local offline sin servidores externos: código abierto, formato .kdbx auditado y generador criptográfico integrado.",
                "100% local offline vault with no external servers: open source, audited .kdbx format, and built-in cryptographic generator."
            ),
            storeUrl = "https://f-droid.org/packages/com.kunzisoft.keepass.free/",
            storeLabel = "F-Droid"
        ),
        RecommendedAppOption(
            name = "Bitwarden",
            packageNames = listOf("com.x8bit.bitwarden"),
            points = 8,
            tierLabel = trSync("Muy recomendada · +8 pts", "Highly recommended · +8 pts"),
            reason = trSync(
                "Gestor de código abierto auditado con cifrado Zero-Knowledge, generador de contraseñas y sincronización cifrada.",
                "Audited open-source manager with Zero-Knowledge encryption, password generator, and encrypted sync."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=com.x8bit.bitwarden",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Proton Pass",
            packageNames = listOf("proton.android.pass"),
            points = 7,
            tierLabel = trSync("Buena opción · +7 pts", "Good option · +7 pts"),
            reason = trSync(
                "Bóveda cifrada de extremo a extremo de código abierto, con generador de claves y alias de correo para ocultar tu email real.",
                "Open-source end-to-end encrypted vault with password generator and email aliases to hide your real address."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=proton.android.pass",
            storeLabel = "Play Store"
        )
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Reutilizar la misma contraseña en distintos servicios es la causa principal de robo de cuentas cuando ocurre una filtración de datos. Un gestor te permite usar claves únicas y largas en cada sitio sin tener que memorizarlas.",
            "Reusing the same password across services is the leading cause of account takeovers after a data breach. A password manager lets you use long, unique passwords on every site without memorizing them."
        ),
        whatWeCheck = trSync(
            "Centinela consulta AutofillManager y la configuración segura del sistema para confirmar si tienes un servicio de autocompletado de credenciales activo (como Bitwarden, Proton Pass o KeePassDX).",
            "Centinela queries AutofillManager and secure system settings to confirm whether you have a credential autofill service enabled (such as Bitwarden, Proton Pass, or KeePassDX)."
        ),
        stepByStepFix = listOf(
            trSync(
                "Instala un gestor de contraseñas auditado y confiable (por ejemplo Garras de Noctua, KeePassDX, Bitwarden o Proton Pass).",
                "Install a trusted, audited password manager (such as Noctua Garras, KeePassDX, Bitwarden, or Proton Pass)."
            ),
            trSync(
                "Abre Ajustes → Contraseñas y cuentas (o Sistema → Servicio de autocompletado).",
                "Open Settings → Passwords & accounts (or System → Autofill service)."
            ),
            trSync(
                "Selecciona tu gestor de contraseñas como servicio predeterminado.",
                "Select your password manager as the default service."
            ),
            trSync(
                "Protege tu bóveda con una contraseña maestra larga y única.",
                "Protect your vault with a long, unique master password."
            )
        ),
        securityScale = listOf(
            trSync(
                "Memorizar o repetir contraseñas (Alto riesgo)",
                "Memorizing or reusing passwords (High risk)"
            ) to trSync(
                "Lleva a usar claves cortas o repetidas; si se filtra un servicio, quedan expuestos todos los demás.",
                "Leads to short or reused passwords; if one service is breached, all others are exposed."
            ),
            trSync(
                "Autocompletado básico del navegador (Riesgo moderado)",
                "Basic browser autofill (Moderate risk)"
            ) to trSync(
                "Cómodo, pero suele carecer de aislamiento y, al no estar respaldado por una contraseña maestra independiente, las claves almacenadas pueden ser extraídas con facilidad por malware o con acceso a la sesión.",
                "Convenient, but often lacks isolation and, without an independent master password, stored credentials can be easily extracted by malware or session access."
            ),
            trSync(
                "Gestor dedicado o bóveda cifrada local (Recomendado)",
                "Dedicated manager or local encrypted vault (Recommended)"
            ) to trSync(
                "Genera claves aleatorias únicas para cada cuenta, cifra la base de datos con una contraseña maestra y reduce errores de phishing al autocompletar solo en dominios legítimos.",
                "Generates unique random passwords for each account, encrypts the database with a master password, and reduces phishing risk by autofilling only on legitimate domains."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, buildBaseOptions())
        val autofillManager = context.getSystemService(AutofillManager::class.java)
        val configuredComponentRaw = try {
            Settings.Secure.getString(context.contentResolver, "autofill_service")
        } catch (_: Exception) {
            null
        }

        val hasEnabledViaApi = try {
            autofillManager?.hasEnabledAutofillServices() == true
        } catch (_: Exception) {
            false
        }

        val configuredPackage = configuredComponentRaw?.let {
            ComponentName.unflattenFromString(it)?.packageName
        }
        val activeRecommended = evaluated.firstOrNull { opt ->
            configuredPackage != null && opt.packageNames.contains(configuredPackage)
        }
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val hasConfiguredService = hasEnabledViaApi || !configuredComponentRaw.isNullOrBlank()
        val maxPts = 9

        if (autofillManager == null && !hasConfiguredService && bestInstalled == null) {
            return SecurityCheck(
                id = checkId,
                title = trSync("Gestor de Contraseñas", "Password Manager"),
                shortDescription = trSync(
                    "El servicio de autocompletado del sistema no está disponible.",
                    "System autofill service is not available."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "El dispositivo no reportó soporte para la API nativa de AutofillManager.",
                    "The device did not report support for the native AutofillManager API."
                ),
                category = CheckCategory.IDENTITY_CREDENTIALS,
                rank = UserRank.APRENDIZ,
                pointsWeight = maxPts,
                earnedPoints = 0,
                remedyAction = RemedyAction.None,
                education = buildEducation(),
                recommendedApps = evaluated
            )
        }

        return when {
            activeRecommended != null -> {
                SecurityCheck(
                    id = checkId,
                    title = trSync("Gestor de Contraseñas", "Password Manager"),
                    shortDescription = trSync(
                        "Autocompletado activo (${activeRecommended.name} · +${activeRecommended.points} pts).",
                        "Autofill active (${activeRecommended.name} · +${activeRecommended.points} pts)."
                    ),
                    status = CheckStatus.SECURE,
                    technicalDetails = trSync(
                        "El sistema tiene configurado '${activeRecommended.name}' como gestor y generador en Autocompletado (+${activeRecommended.points}/$maxPts pts).",
                        "The system is configured with '${activeRecommended.name}' as your autofill manager and generator (+${activeRecommended.points}/$maxPts pts)."
                    ),
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = activeRecommended.points,
                    remedyAction = RemedyAction.None,
                    education = buildEducation(),
                    recommendedApps = evaluated
                )
            }
            hasConfiguredService -> {
                val serviceLabel = resolveAutofillAppName(context, configuredComponentRaw)
                    ?: trSync("Servicio del sistema", "System service")
                val earned = if (bestInstalled != null) {
                    (bestInstalled.points - 2).coerceAtLeast(5)
                } else {
                    5
                }
                val description = trSync(
                    "Autocompletado activo ($serviceLabel · +$earned pts).",
                    "Autofill active ($serviceLabel · +$earned pts)."
                )
                val details = if (bestInstalled != null) {
                    trSync(
                        "Tienes activo '$serviceLabel' (+$earned/$maxPts pts), aunque ${bestInstalled.name} ya está instalado. Selecciónalo en Autocompletado para alcanzar +${bestInstalled.points} pts.",
                        "You have '$serviceLabel' active (+$earned/$maxPts pts), although ${bestInstalled.name} is already installed. Select it in Autofill to reach +${bestInstalled.points} pts."
                    )
                } else {
                    trSync(
                        "Tienes activo '$serviceLabel' como autocompletado (+$earned/$maxPts pts). Migrar a KeePassDX (+9 pts), Bitwarden (+8 pts) o Proton Pass (+7 pts) te da cifrado Zero-Knowledge auditable.",
                        "You have '$serviceLabel' active for autofill (+$earned/$maxPts pts). Migrating to KeePassDX (+9 pts), Bitwarden (+8 pts), or Proton Pass (+7 pts) gives you auditable Zero-Knowledge encryption."
                    )
                }

                SecurityCheck(
                    id = checkId,
                    title = trSync("Gestor de Contraseñas", "Password Manager"),
                    shortDescription = description,
                    status = CheckStatus.WARNING,
                    technicalDetails = details,
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = earned,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_PRIVACY_SETTINGS,
                        label = trSync("Cambiar Autocompletado", "Change Autofill"),
                        fallbackActions = listOf(Settings.ACTION_SETTINGS)
                    ),
                    education = buildEducation(),
                    recommendedApps = evaluated
                )
            }
            bestInstalled != null -> {
                val partial = (bestInstalled.points - 3).coerceAtLeast(3)
                SecurityCheck(
                    id = checkId,
                    title = trSync("Gestor de Contraseñas", "Password Manager"),
                    shortDescription = trSync(
                        "${bestInstalled.name} instalado, falta activar Autocompletado (+$partial pts).",
                        "${bestInstalled.name} installed, enable Autofill (+$partial pts)."
                    ),
                    status = CheckStatus.WARNING,
                    technicalDetails = trSync(
                        "Tienes instalado ${bestInstalled.name}, pero no está seleccionado en el Autocompletado del sistema. Actívalo para obtener +${bestInstalled.points}/$maxPts pts.",
                        "${bestInstalled.name} is installed, but not selected as the system Autofill service. Enable it to earn +${bestInstalled.points}/$maxPts pts."
                    ),
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = partial,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_PRIVACY_SETTINGS,
                        label = trSync("Activar Autocompletado", "Enable Autofill"),
                        fallbackActions = listOf(Settings.ACTION_SETTINGS)
                    ),
                    education = buildEducation(),
                    recommendedApps = evaluated
                )
            }
            else -> {
                SecurityCheck(
                    id = checkId,
                    title = trSync("Gestor de Contraseñas", "Password Manager"),
                    shortDescription = trSync(
                        "Sin gestor de contraseñas configurado (0/$maxPts pts).",
                        "No password manager configured (0/$maxPts pts)."
                    ),
                    status = CheckStatus.WARNING,
                    technicalDetails = trSync(
                        "No hay un servicio de autocompletado activo en Android. Configura KeePassDX (+9 pts), Bitwarden (+8 pts) o Proton Pass (+7 pts).",
                        "No autofill service is active on Android. Configure KeePassDX (+9 pts), Bitwarden (+8 pts), or Proton Pass (+7 pts)."
                    ),
                    category = CheckCategory.IDENTITY_CREDENTIALS,
                    rank = UserRank.APRENDIZ,
                    pointsWeight = maxPts,
                    earnedPoints = 0,
                    remedyAction = RemedyAction.OpenSettings(
                        intentAction = Settings.ACTION_PRIVACY_SETTINGS,
                        label = trSync("Configurar Autocompletado", "Configure Autofill"),
                        fallbackActions = listOf(
                            Settings.ACTION_INPUT_METHOD_SETTINGS,
                            Settings.ACTION_SETTINGS
                        )
                    ),
                    education = buildEducation(),
                    recommendedApps = evaluated
                )
            }
        }
    }

    private fun resolveAutofillAppName(context: Context, componentRaw: String?): String? {
        if (componentRaw.isNullOrBlank()) return null
        val component = ComponentName.unflattenFromString(componentRaw) ?: return null
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(component.packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            component.packageName
        }
    }
}
