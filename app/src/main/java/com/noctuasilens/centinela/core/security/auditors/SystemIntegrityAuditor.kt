package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import java.io.File

/**
 * Diagnóstico (Nivel Centinela): Integridad del Sistema Operativo (Root / Test-Keys)
 * Verifica indicadores locales de privilegios root o compilaciones no oficiales.
 */
class SystemIntegrityAuditor : SecurityAuditor {
    override val checkId: String = "system_integrity"

    private val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/sd/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/su/bin/su"
    )

    private val rootPackages = listOf(
        "com.topjohnwu.magisk",
        "eu.chainfire.supersu",
        "me.weishu.kernelsu",
        "me.bmax.apatch"
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Un dispositivo con acceso root o una ROM sin firmas oficiales (test-keys) rompe el modelo de aislamiento de Android (sandbox). Si una app maliciosa obtiene privilegios de superusuario, puede leer datos de cualquier otra aplicación, incluidas bóvedas y bancos.",
            "A rooted device or a ROM without official signatures (test-keys) breaks Android's isolation model (sandbox). If a malicious app gains superuser privileges, it can read data from any other app, including vaults and banks."
        ),
        whatWeCheck = trSync(
            "Centinela inspecciona localmente las etiquetas de compilación del sistema (Build.TAGS), rutas comunes de binarios 'su' y gestores de superusuario instalados.",
            "Centinela inspects system build tags (Build.TAGS), common 'su' binary paths, and installed superuser managers locally."
        ),
        stepByStepFix = listOf(
            trSync(
                "Para uso diario y bancario, utiliza siempre una compilación oficial firmada (release-keys) con el bootloader bloqueado.",
                "For daily and banking use, always run an officially signed build (release-keys) with a locked bootloader."
            ),
            trSync(
                "Si necesitas experimentar con root o ROMs personalizadas, hazlo en un dispositivo secundario aislado de tus cuentas reales.",
                "If you need to experiment with root or custom ROMs, do so on a secondary device isolated from your real accounts."
            ),
            trSync(
                "Si usas una ROM orientada a privacidad (como GrapheneOS), verifica que mantenga el Arranque Verificado (Verified Boot) activo.",
                "If you use a privacy-focused ROM (such as GrapheneOS), verify that Verified Boot remains enabled."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val education = buildEducation()
        val findings = mutableListOf<String>()

        val tags = Build.TAGS
        if (tags != null && tags.contains("test-keys", ignoreCase = true)) {
            findings.add(trSync("Compilación con test-keys", "Build signed with test-keys"))
        }

        val foundSu = suPaths.any { path ->
            try {
                File(path).exists()
            } catch (_: Exception) {
                false
            }
        }
        if (foundSu) {
            findings.add(trSync("Binario 'su' detectado en el sistema", "'su' binary detected on the system"))
        }

        val pm = context.packageManager
        val foundRootApp = rootPackages.any { pkg ->
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            } catch (_: Exception) {
                false
            }
        }
        if (foundRootApp) {
            findings.add(trSync("Gestor de privilegios root instalado", "Root privilege manager installed"))
        }

        return if (findings.isEmpty()) {
            SecurityCheck(
                id = checkId,
                title = trSync("Integridad del Sistema", "System Integrity"),
                shortDescription = trSync(
                    "Entorno íntegro sin indicadores de root ni test-keys.",
                    "Intact environment with no root or test-keys indicators."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "El sistema operativo reporta firmas oficiales y no se detectaron binarios 'su' ni gestores de superusuario que comprometan el aislamiento.",
                    "The operating system reports official signatures and no 'su' binaries or superuser managers compromising app isolation were detected."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = 8,
                remedyAction = RemedyAction.None,
                education = education
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = trSync("Integridad del Sistema", "System Integrity"),
                shortDescription = trSync(
                    "Se detectaron indicadores de modificación del SO.",
                    "Indicators of OS modification were detected."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Hallazgos locales de integridad:\n• ${findings.joinToString("\n• ")}",
                    "Local integrity findings:\n• ${findings.joinToString("\n• ")}"
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = 8,
                remedyAction = RemedyAction.None,
                education = education
            )
        }
    }
}
