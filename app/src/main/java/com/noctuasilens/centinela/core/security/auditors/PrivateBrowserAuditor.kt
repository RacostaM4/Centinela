package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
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
 * Diagnóstico: Navegador Web Privado y Predeterminado
 * Evalúa si el usuario utiliza un navegador con bloqueo de rastreadores o motor independiente
 * de Chromium, asignando puntuación escalonada (hasta 5 pts).
 */
class PrivateBrowserAuditor : SecurityAuditor {
    override val checkId: String = "private_browser"

    private fun buildBaseOptions(): List<RecommendedAppOption> = listOf(
        RecommendedAppOption(
            name = "Firefox / Mull (Gecko)",
            packageNames = listOf(
                "org.mozilla.firefox",
                "org.mozilla.fenix",
                "org.mozilla.fennec_fdroid",
                "us.spotco.fennec_dos",
                "org.mozilla.klar",
                "org.mozilla.focus"
            ),
            points = 5,
            tierLabel = trSync("Recomendada Noctua · +5 pts", "Noctua Recommended · +5 pts"),
            reason = trSync(
                "Motor Gecko independiente de Chromium/Google, soporte real de extensiones como uBlock Origin y modo Solo-HTTPS.",
                "Gecko engine independent of Chromium/Google, full support for extensions like uBlock Origin, and HTTPS-Only mode."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=org.mozilla.firefox",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Brave Browser",
            packageNames = listOf("com.brave.browser", "com.brave.browser_beta"),
            points = 3,
            tierLabel = trSync("Buena opción · +3 pts", "Good option · +3 pts"),
            reason = trSync(
                "Bloqueo nativo de rastreadores, publicidad y huella digital (fingerprinting) sin configurar extensiones, aunque basado en Chromium.",
                "Built-in blocking of trackers, ads, and fingerprinting with zero extension setup, though based on Chromium."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=com.brave.browser",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "DuckDuckGo Browser",
            packageNames = listOf("com.duckduckgo.mobile.android"),
            points = 3,
            tierLabel = trSync("Buena opción · +3 pts", "Good option · +3 pts"),
            reason = trSync(
                "Limpieza instantánea de pestañas y cookies, bloqueo de rastreadores y buscador privado por defecto.",
                "Instant tab and cookie clearing, tracker blocking, and private search by default."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=com.duckduckgo.mobile.android",
            storeLabel = "Play Store"
        )
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "El navegador es la puerta principal de tu vida digital: si usas un navegador comercial con telemetría o sin bloqueo de rastreadores, decenas de empresas perfilan todo lo que buscas, lees y compras.",
            "Your browser is the main gateway to your digital life: if you use a commercial browser with telemetry or weak tracker blocking, dozens of companies profile everything you search, read, and buy."
        ),
        whatWeCheck = trSync(
            "Centinela detecta tu navegador predeterminado y comprueba qué navegadores enfocados en privacidad tienes instalados para otorgar puntos según su arquitectura y protección.",
            "Centinela detects your default browser and checks which privacy-focused browsers are installed, awarding points based on their architecture and protection."
        ),
        stepByStepFix = listOf(
            trSync(
                "Instala una de las opciones recomendadas abajo (Firefox con uBlock Origin para máxima independencia +5 pts, o Brave / DuckDuckGo +3 pts).",
                "Install one of the recommended options below (Firefox with uBlock Origin for maximum independence +5 pts, or Brave / DuckDuckGo +3 pts)."
            ),
            trSync(
                "Pulsa 'Elegir navegador predeterminado' para asignarlo como navegador principal del sistema.",
                "Tap 'Choose default browser' to set it as the system default browser."
            ),
            trSync(
                "En Firefox, abre Complementos → instala uBlock Origin y activa 'Modo Solo HTTPS' en Ajustes.",
                "In Firefox, open Add-ons → install uBlock Origin and enable 'HTTPS-Only Mode' in Settings."
            )
        ),
        securityScale = listOf(
            trSync(
                "Navegador comercial con telemetría (0 pts)",
                "Commercial browser with telemetry (0 pts)"
            ) to trSync(
                "Chrome, Samsung Internet o navegadores OEM envían métricas de uso y carecen de bloqueo estricto de rastreadores.",
                "Chrome, Samsung Internet, or OEM browsers send usage metrics and lack strict tracker blocking."
            ),
            trSync(
                "Chromium endurecido: Brave o DuckDuckGo (+3 pts)",
                "Hardened Chromium: Brave or DuckDuckGo (+3 pts)"
            ) to trSync(
                "Excelente bloqueo de rastreadores de fábrica, aunque sigue dependiendo del motor Chromium.",
                "Excellent out-of-the-box tracker blocking, though still based on the Chromium engine."
            ),
            trSync(
                "Motor independiente bien configurado: Firefox / Mull + uBlock (+5 pts)",
                "Well-configured independent engine: Firefox / Mull + uBlock (+5 pts)"
            ) to trSync(
                "Rompe el monopolio de Chromium, evita telemetría publicitaria y permite filtrado avanzado con uBlock Origin.",
                "Breaks the Chromium monopoly, avoids advertising telemetry, and enables advanced filtering with uBlock Origin."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, buildBaseOptions())
        val defaultBrowserPkg = resolveDefaultBrowserPackage(context)
        val bestInstalled = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }
        val defaultMatchesOption = evaluated.firstOrNull { opt ->
            defaultBrowserPkg != null && opt.packageNames.contains(defaultBrowserPkg)
        }

        val maxPts = 5
        val earned = when {
            defaultMatchesOption != null -> defaultMatchesOption.points
            bestInstalled != null -> (bestInstalled.points - 1).coerceAtLeast(1)
            else -> 0
        }

        val status = if (defaultMatchesOption != null) CheckStatus.SECURE else CheckStatus.WARNING

        val shortDesc = when {
            defaultMatchesOption != null ->
                trSync(
                    "Navegador principal: ${defaultMatchesOption.name} (+${defaultMatchesOption.points} pts).",
                    "Default browser: ${defaultMatchesOption.name} (+${defaultMatchesOption.points} pts)."
                )
            bestInstalled != null ->
                trSync(
                    "${bestInstalled.name} instalado, pero no es predeterminado (+$earned/$maxPts pts).",
                    "${bestInstalled.name} installed, but not set as default (+$earned/$maxPts pts)."
                )
            else ->
                trSync(
                    "Sin navegador privado detectado (0/$maxPts pts).",
                    "No private browser detected (0/$maxPts pts)."
                )
        }

        val techDetails = when {
            defaultMatchesOption != null && defaultMatchesOption.points == maxPts ->
                trSync(
                    "Usas ${defaultMatchesOption.name} como navegador predeterminado (+${defaultMatchesOption.points}/$maxPts pts). Recuerda complementar Firefox con uBlock Origin para máxima defensa.",
                    "You use ${defaultMatchesOption.name} as your default browser (+${defaultMatchesOption.points}/$maxPts pts). Remember to pair Firefox with uBlock Origin for maximum defense."
                )
            defaultMatchesOption != null ->
                trSync(
                    "Usas ${defaultMatchesOption.name} (+${defaultMatchesOption.points}/$maxPts pts). Si buscas evitar el motor Chromium y alcanzar +$maxPts pts, considera Firefox + uBlock Origin.",
                    "You use ${defaultMatchesOption.name} (+${defaultMatchesOption.points}/$maxPts pts). To avoid the Chromium engine and reach +$maxPts pts, consider Firefox + uBlock Origin."
                )
            bestInstalled != null -> {
                val pkgLabel = defaultBrowserPkg ?: trSync("sistema", "system")
                trSync(
                    "Se detectó ${bestInstalled.name} instalado (+$earned/$maxPts pts), pero tu navegador predeterminado sigue siendo otro ($pkgLabel). Cámbialo en Ajustes para obtener +${bestInstalled.points} pts y proteger cada enlace.",
                    "${bestInstalled.name} is installed (+$earned/$maxPts pts), but your default browser is still another app ($pkgLabel). Change it in Settings to earn +${bestInstalled.points} pts and protect every link."
                )
            }
            else -> {
                val pkgLabel = defaultBrowserPkg ?: trSync("estándar", "standard")
                trSync(
                    "Tu navegador actual ($pkgLabel) no ofrece aislamiento avanzado ni bloqueo estricto de rastreadores. Instala Firefox (+5 pts), Brave (+3 pts) o DuckDuckGo (+3 pts).",
                    "Your current browser ($pkgLabel) does not offer advanced isolation or strict tracker blocking. Install Firefox (+5 pts), Brave (+3 pts), or DuckDuckGo (+3 pts)."
                )
            }
        }

        val remedy = if (defaultMatchesOption == null) {
            RemedyAction.OpenSettings(
                intentAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                label = trSync("Elegir navegador predeterminado", "Choose default browser"),
                fallbackActions = listOf(Settings.ACTION_APPLICATION_SETTINGS)
            )
        } else {
            RemedyAction.None
        }

        return SecurityCheck(
            id = checkId,
            title = trSync("Navegador Web Privado", "Private Web Browser"),
            shortDescription = shortDesc,
            status = status,
            technicalDetails = techDetails,
            category = CheckCategory.PRIVATE_BROWSER,
            rank = UserRank.APRENDIZ,
            pointsWeight = maxPts,
            earnedPoints = earned,
            remedyAction = remedy,
            education = buildEducation(),
            recommendedApps = evaluated
        )
    }

    private fun resolveDefaultBrowserPackage(context: Context): String? {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
        val pm = context.packageManager
        val resolveInfo = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Exception) {
            null
        }
        val pkg = resolveInfo?.activityInfo?.packageName
        return if (pkg == null || pkg == "android") null else pkg
    }
}
