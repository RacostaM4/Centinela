package com.noctuasilens.centinela.core.security.auditors

import android.Manifest
import android.app.AppOpsManager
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
 * Diagnóstico (Nivel Vigilante): Control de Instalación de Apps Desconocidas (Sideloading)
 * Componente SDK: PackageManager (REQUEST_INSTALL_PACKAGES)
 * Criterio: Detecta apps de terceros (navegadores, mensajería, gestores de archivos) con permiso
 * activo para instalar APKs externos.
 */
class UnknownSourcesAuditor : SecurityAuditor {
    override val checkId: String = "unknown_sources"

    private val trustedStorePackages = setOf(
        "com.android.vending",          // Google Play Store
        "org.fdroid.fdroid",            // F-Droid
        "com.aurora.store",             // Aurora Store
        "dev.imranr.obtainium",         // Obtainium
        "com.sec.android.app.samsungapps" // Galaxy Store
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "La vía más común de infección por troyanos bancarios y spyware en Android es la instalación de archivos APK descargados desde navegadores o chats (WhatsApp, Telegram). Revocar el permiso 'Instalar apps desconocidas' cierra esa puerta de entrada.",
            "The most common way banking trojans and spyware infect Android is through APK files downloaded from browsers or chats (WhatsApp, Telegram). Revoking the 'Install unknown apps' permission closes that entry point."
        ),
        whatWeCheck = trSync(
            "Centinela revisa qué aplicaciones de terceros (como navegadores o apps de mensajería) tienen concedido el permiso REQUEST_INSTALL_PACKAGES para instalar otras aplicaciones.",
            "Centinela checks which third-party apps (such as browsers or messaging apps) are granted the REQUEST_INSTALL_PACKAGES permission to install other apps."
        ),
        stepByStepFix = listOf(
            trSync(
                "Pulsa 'Revisar fuentes' para abrir los ajustes de acceso especial / aplicaciones.",
                "Tap 'Review sources' to open special app access / application settings."
            ),
            trSync(
                "Entra en 'Acceso especial de apps' → 'Instalar apps desconocidas'.",
                "Go to 'Special app access' → 'Install unknown apps'."
            ),
            trSync(
                "Desactiva el permiso en navegadores (Chrome, Brave, etc.), apps de mensajería (WhatsApp, Telegram) y exploradores de archivos.",
                "Turn off the permission for browsers (Chrome, Brave, etc.), messaging apps (WhatsApp, Telegram), and file managers."
            ),
            trSync(
                "Si necesitas instalar un APK verificado puntualmente, activa el permiso solo para ese momento y vuelve a apagarlo al terminar.",
                "If you ever need to install a verified APK, enable the permission temporarily and turn it off again once finished."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val education = buildEducation()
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

        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
        val installersEnabled = mutableListOf<String>()

        for (pkg in packages) {
            val appInfo = pkg.applicationInfo ?: continue
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp || pkg.packageName in trustedStorePackages) continue

            val requested = pkg.requestedPermissions ?: continue
            val flags = pkg.requestedPermissionsFlags ?: continue

            val index = requested.indexOf(Manifest.permission.REQUEST_INSTALL_PACKAGES)
            if (index >= 0) {
                val manifestGranted =
                    (flags.getOrNull(index) ?: 0) and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
                if (isInstallPackagesAllowed(appOps, appInfo.uid, pkg.packageName, manifestGranted)) {
                    installersEnabled.add(appInfo.loadLabel(pm).toString())
                }
            }
        }

        return if (installersEnabled.isEmpty()) {
            SecurityCheck(
                id = checkId,
                title = trSync("Apps de origen externo", "Unknown app installs"),
                shortDescription = trSync(
                    "Ninguna app de terceros puede instalar APKs.",
                    "No third-party app can install APKs."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "No se detectaron navegadores, chats ni utilidades de terceros con permiso activo para instalar aplicaciones externas.",
                    "No third-party browsers, chats, or utilities were detected with permission to install external apps."
                ),
                category = CheckCategory.APP_INSTALLATION,
                rank = UserRank.VIGILANTE,
                pointsWeight = 6,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            val preview = installersEnabled.take(5).joinToString("\n• ")
            val extra = if (installersEnabled.size > 5) {
                trSync("\n… y ${installersEnabled.size - 5} más.", "\n… and ${installersEnabled.size - 5} more.")
            } else {
                ""
            }
            SecurityCheck(
                id = checkId,
                title = trSync("Apps de origen externo", "Unknown app installs"),
                shortDescription = trSync(
                    "${installersEnabled.size} apps autorizadas para instalar APKs.",
                    "${installersEnabled.size} apps allowed to install APKs."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Estas aplicaciones tienen permiso para instalar otras apps externas:\n• $preview$extra",
                    "These applications have permission to install other external apps:\n• $preview$extra"
                ),
                category = CheckCategory.APP_INSTALLATION,
                rank = UserRank.VIGILANTE,
                pointsWeight = 6,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    label = trSync("Revisar fuentes", "Review sources"),
                    fallbackActions = listOf(
                        Settings.ACTION_APPLICATION_SETTINGS,
                        Settings.ACTION_SECURITY_SETTINGS
                    )
                ),
                education = education
            )
        }
    }

    private fun isInstallPackagesAllowed(
        appOps: AppOpsManager?,
        uid: Int,
        packageName: String,
        manifestGranted: Boolean
    ): Boolean {
        if (appOps == null) return manifestGranted
        val mode = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                appOps.unsafeCheckOpNoThrow(
                    OPSTR_REQUEST_INSTALL_PACKAGES,
                    uid,
                    packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    OPSTR_REQUEST_INSTALL_PACKAGES,
                    uid,
                    packageName
                )
            }
        } catch (_: SecurityException) {
            return manifestGranted
        } catch (_: Exception) {
            return manifestGranted
        }
        return resolveInstallAppOpAllowed(mode, manifestGranted)
    }

    private companion object {
        // Matches AOSP AppOpsManager.OPSTR_REQUEST_INSTALL_PACKAGES (@SystemApi in public android.jar)
        const val OPSTR_REQUEST_INSTALL_PACKAGES = "android:request_install_packages"
    }
}

internal fun resolveInstallAppOpAllowed(mode: Int, manifestGranted: Boolean): Boolean =
    when (mode) {
        AppOpsManager.MODE_ALLOWED, AppOpsManager.MODE_FOREGROUND -> true
        AppOpsManager.MODE_IGNORED, AppOpsManager.MODE_ERRORED -> false
        AppOpsManager.MODE_DEFAULT -> manifestGranted
        else -> manifestGranted
    }
