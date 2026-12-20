package com.noctuasilens.centinela.core.security.auditors

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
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

/**
 * Diagnóstico (Nivel Aprendiz): Auditoría Inteligente de Permisos Anómalos
 * Componente SDK: PackageManager.getInstalledPackages + ApplicationInfo.category
 * Criterio: En lugar de alertar por apps donde el permiso es esperado (ej. cámara en redes sociales),
 * detecta permisos de alto riesgo o inusuales según la categoría y propósito de cada app.
 */
class SensitivePermissionsAuditor : SecurityAuditor {
    override val checkId: String = "sensitive_permissions"

    private val simpleUtilityKeywords = listOf(
        "flashlight", "linterna", "torch",
        "calculator", "calculadora",
        "wallpaper", "fondo",
        "clock", "reloj", "alarm", "alarma",
        "compass", "brujula", "brújula",
        "cleaner", "limpiador", "booster",
        "notes", "notas", "notepad"
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "El mayor riesgo no es que una app de videollamadas use la cámara, sino que una utilidad simple (como una linterna, calculadora o juego) tenga acceso a tu micrófono, ubicación, contactos o SMS sin necesitarlo.",
            "The biggest risk is not a video-calling app using the camera, but a simple utility (such as a flashlight, calculator, or game) having access to your microphone, location, contacts, or SMS without needing it."
        ),
        whatWeCheck = trSync(
            "Centinela analiza localmente las apps instaladas por el usuario y cruza sus permisos concedidos con su categoría para detectar únicamente permisos inusuales o de alto riesgo (como SMS, registro de llamadas o ubicación continua en apps que no lo justifican).",
            "Centinela locally analyzes user-installed apps and cross-references their granted permissions with their category to flag only unusual or high-risk permissions (such as SMS, call logs, or background location in apps that do not justify them)."
        ),
        stepByStepFix = listOf(
            trSync(
                "Pulsa 'Revisar permisos' para abrir Seguridad y privacidad y entra en 'Administrador de permisos'.",
                "Tap 'Review permissions' to open Security & privacy, then go to 'Permission manager'."
            ),
            trSync(
                "Revisa las categorías críticas: SMS, Registro de llamadas, Ubicación, Micrófono y Cámara.",
                "Review critical categories: SMS, Call logs, Location, Microphone, and Camera."
            ),
            trSync(
                "Revoca cualquier permiso concedido a apps que no necesiten ese acceso para su función principal.",
                "Revoke any permission granted to apps that do not need that access for their core function."
            ),
            trSync(
                "Activa 'Pausar actividad de la app si no se usa' para que Android revoque permisos automáticamente en apps inactivas.",
                "Enable 'Pause app activity if unused' so Android automatically revokes permissions from inactive apps."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val pm = context.packageManager
        val packages = try {
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val anomalousApps = mutableListOf<String>()

        for (pkg in packages) {
            val appInfo = pkg.applicationInfo ?: continue
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp || pkg.packageName == context.packageName) continue

            val granted = extractGrantedPermissions(pkg)
            if (granted.isEmpty()) continue

            val appName = appInfo.loadLabel(pm).toString()
            val suspiciousReasons = evaluateAnomalies(
                appName = appName,
                packageName = pkg.packageName,
                category = appInfo.category,
                granted = granted
            )

            if (suspiciousReasons.isNotEmpty()) {
                anomalousApps.add("$appName (${suspiciousReasons.joinToString(", ")})")
            }
        }

        return if (anomalousApps.isEmpty()) {
            SecurityCheck(
                id = checkId,
                title = trSync("Permisos de Aplicaciones", "App Permissions"),
                shortDescription = trSync(
                    "Sin permisos inusuales detectados en tus apps.",
                    "No unusual permissions detected in your apps."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "No se detectaron aplicaciones de terceros con permisos desproporcionados para su categoría (como SMS, llamadas o sensores en utilidades/juegos).",
                    "No third-party apps were detected with disproportionate permissions for their category (such as SMS, call logs, or sensors in utilities/games)."
                ),
                category = CheckCategory.APP_PERMISSIONS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
        } else {
            val preview = anomalousApps.take(5).joinToString("\n• ")
            val extra = if (anomalousApps.size > 5) {
                val more = anomalousApps.size - 5
                trSync("\n… y $more más.", "\n… and $more more.")
            } else {
                ""
            }
            SecurityCheck(
                id = checkId,
                title = trSync("Permisos de Aplicaciones", "App Permissions"),
                shortDescription = trSync(
                    "${anomalousApps.size} apps con permisos inusuales o de alto riesgo.",
                    "${anomalousApps.size} apps with unusual or high-risk permissions."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Se detectaron permisos poco habituales para el tipo de aplicación:\n• $preview$extra",
                    "Unusual permissions were detected for the app type:\n• $preview$extra"
                ),
                category = CheckCategory.APP_PERMISSIONS,
                rank = UserRank.APRENDIZ,
                pointsWeight = 7,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = trSync("Revisar permisos", "Review permissions"),
                    fallbackActions = listOf(
                        Settings.ACTION_PRIVACY_SETTINGS,
                        Settings.ACTION_APPLICATION_SETTINGS
                    )
                ),
                education = buildEducation()
            )
        }
    }

    private fun extractGrantedPermissions(pkg: PackageInfo): Set<String> {
        val requested = pkg.requestedPermissions ?: return emptySet()
        val flags = pkg.requestedPermissionsFlags ?: return emptySet()
        val granted = mutableSetOf<String>()
        for (i in requested.indices) {
            val isGranted = (flags.getOrNull(i) ?: 0) and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
            if (isGranted) granted.add(requested[i])
        }
        return granted
    }

    private fun evaluateAnomalies(
        appName: String,
        packageName: String,
        category: Int,
        granted: Set<String>
    ): List<String> {
        val reasons = mutableListOf<String>()
        val normalized = "${appName.lowercase()} ${packageName.lowercase()}"
        val isSimpleUtility = simpleUtilityKeywords.any { normalized.contains(it) }

        // 1. Permisos críticos casi nunca justificados en apps de terceros
        if (Manifest.permission.READ_SMS in granted || Manifest.permission.RECEIVE_SMS in granted) {
            reasons.add(trSync("Lectura de SMS", "SMS access"))
        }
        if (Manifest.permission.READ_CALL_LOG in granted) {
            reasons.add(trSync("Registro de llamadas", "Call logs"))
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            Manifest.permission.ACCESS_BACKGROUND_LOCATION in granted &&
            category != ApplicationInfo.CATEGORY_MAPS
        ) {
            reasons.add(trSync("Ubicación en 2º plano", "Background location"))
        }

        // 2. Permisos inusuales según categoría o utilidad simple
        if (isSimpleUtility) {
            if (Manifest.permission.RECORD_AUDIO in granted) reasons.add(trSync("Micrófono en utilidad", "Microphone in utility"))
            if (Manifest.permission.ACCESS_FINE_LOCATION in granted) reasons.add(trSync("Ubicación en utilidad", "Location in utility"))
            if (Manifest.permission.READ_CONTACTS in granted) reasons.add(trSync("Contactos en utilidad", "Contacts in utility"))
            if (Manifest.permission.CAMERA in granted) reasons.add(trSync("Cámara en utilidad", "Camera in utility"))
        } else if (category == ApplicationInfo.CATEGORY_GAME) {
            if (Manifest.permission.READ_CONTACTS in granted) reasons.add(trSync("Contactos en juego", "Contacts in game"))
            if (Manifest.permission.ACCESS_FINE_LOCATION in granted) reasons.add(trSync("Ubicación en juego", "Location in game"))
            if (Manifest.permission.CAMERA in granted) reasons.add(trSync("Cámara en juego", "Camera in game"))
        } else if (category == ApplicationInfo.CATEGORY_AUDIO || category == ApplicationInfo.CATEGORY_VIDEO) {
            if (Manifest.permission.READ_CONTACTS in granted) reasons.add(trSync("Contactos en app multimedia", "Contacts in media app"))
            if (Manifest.permission.ACCESS_FINE_LOCATION in granted) reasons.add(trSync("Ubicación en app multimedia", "Location in media app"))
        }

        return reasons.distinct()
    }
}
