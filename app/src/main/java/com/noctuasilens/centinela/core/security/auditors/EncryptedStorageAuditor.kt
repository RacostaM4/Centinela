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
 * Diagnóstico: Almacenamiento en la Nube Cifrado E2EE o Sincronización Local
 * Evalúa si el usuario utiliza herramientas de respaldo y nube donde solo él controla las llaves.
 */
class EncryptedStorageAuditor : SecurityAuditor {
    override val checkId: String = "encrypted_storage"

    private fun buildBaseOptions(): List<RecommendedAppOption> = listOf(
        RecommendedAppOption(
            name = "Cryptomator / Syncthing",
            packageNames = listOf(
                "org.cryptomator",
                "com.nutomic.syncthingandroid",
                "com.github.catfriend1.syncthingandroid"
            ),
            points = 5,
            tierLabel = trSync("Recomendada Noctua · +5 pts", "Noctua Recommended · +5 pts"),
            reason = trSync(
                "Cifrado del lado del cliente antes de subir archivos (Cryptomator) o sincronización directa P2P sin nube externa (Syncthing).",
                "Client-side encryption before uploading files (Cryptomator) or direct P2P sync without an external cloud (Syncthing)."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=org.cryptomator",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Proton Drive",
            packageNames = listOf("me.proton.android.drive"),
            points = 4,
            tierLabel = trSync("Muy recomendada · +4 pts", "Highly recommended · +4 pts"),
            reason = trSync(
                "Almacenamiento en la nube con cifrado de extremo a extremo (E2EE) y jurisdicción suiza: ni el proveedor puede ver tus archivos.",
                "End-to-end encrypted (E2EE) cloud storage under Swiss jurisdiction: not even the provider can see your files."
            ),
            storeUrl = "https://play.google.com/store/apps/details?id=me.proton.android.drive",
            storeLabel = "Play Store"
        ),
        RecommendedAppOption(
            name = "Nextcloud",
            packageNames = listOf("com.nextcloud.client"),
            points = 3,
            tierLabel = trSync("Buena opción · +3 pts", "Good option · +3 pts"),
            reason = trSync(
                "Alternativa de código abierto para alojar tus archivos y fotos en un servidor propio o proveedor independiente.",
                "Open-source alternative to host your files and photos on your own server or an independent provider."
            ),
            storeUrl = "https://f-droid.org/packages/com.nextcloud.client/",
            storeLabel = "F-Droid"
        )
    )

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Las nubes comerciales tradicionales escanean tus fotografías y documentos, y si tu cuenta principal es suspendida o vulnerada, puedes perder tus recuerdos y archivos críticos.",
            "Traditional commercial clouds scan your photos and documents, and if your main account is suspended or compromised, you can lose your memories and critical files."
        ),
        whatWeCheck = trSync(
            "Centinela detecta mediante PackageManager si cuentas con una solución de almacenamiento cifrado de extremo a extremo o sincronización local P2P.",
            "Centinela checks via PackageManager whether you have an end-to-end encrypted storage or local P2P sync solution installed."
        ),
        stepByStepFix = listOf(
            trSync(
                "Elige una solución según tu flujo: Cryptomator o Syncthing (+5 pts) para control total, Proton Drive (+4 pts) para nube cifrada lista para usar, o Nextcloud (+3 pts).",
                "Choose a solution that fits your workflow: Cryptomator or Syncthing (+5 pts) for full control, Proton Drive (+4 pts) for ready-to-use encrypted cloud, or Nextcloud (+3 pts)."
            ),
            trSync(
                "Configura copias automáticas cifradas siguiendo la regla 3-2-1 (3 copias, 2 medios distintos, 1 fuera de casa).",
                "Set up automatic encrypted backups following the 3-2-1 rule (3 copies, 2 different media, 1 off-site)."
            ),
            trSync(
                "Guarda las llaves de recuperación de tu nube cifrada en tu gestor de contraseñas o en papel seguro.",
                "Store your encrypted cloud recovery keys in your password manager or safely on paper."
            )
        ),
        securityScale = listOf(
            trSync(
                "Solo nube comercial sin E2EE (0 pts)",
                "Commercial cloud without E2EE (0 pts)"
            ) to trSync(
                "El proveedor posee las llaves técnicas y puede escanear o bloquear el acceso a tus archivos.",
                "The provider holds the technical keys and can scan or lock access to your files."
            ),
            trSync(
                "Nube abierta soberana: Nextcloud (+3 pts)",
                "Sovereign open cloud: Nextcloud (+3 pts)"
            ) to trSync(
                "Recuperas el control de dónde viven tus archivos sin depender de grandes tecnológicas.",
                "You regain control over where your files live without relying on Big Tech."
            ),
            trSync(
                "Nube Zero-Knowledge: Proton Drive (+4 pts)",
                "Zero-Knowledge cloud: Proton Drive (+4 pts)"
            ) to trSync(
                "Cifrado de extremo a extremo transparente para fotos y documentos.",
                "Transparent end-to-end encryption for photos and documents."
            ),
            trSync(
                "Cifrado propio o P2P local: Cryptomator / Syncthing (+5 pts)",
                "Own encryption or local P2P: Cryptomator / Syncthing (+5 pts)"
            ) to trSync(
                "Soberanía absoluta: tú cifras antes de subir o sincronizas directo con tu PC sin intermediarios.",
                "Absolute sovereignty: you encrypt before uploading or sync directly with your PC with no intermediaries."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val evaluated = InstalledAppScanner.evaluateOptions(context, buildBaseOptions())
        val education = buildEducation()
        val best = evaluated.filter { it.isInstalled }.maxByOrNull { it.points }

        val maxPts = 5
        val earned = best?.points ?: 0

        return if (best != null) {
            SecurityCheck(
                id = checkId,
                title = trSync("Nube Cifrada / Respaldo Local", "Encrypted Cloud / Local Backup"),
                shortDescription = trSync(
                    "${best.name} detectado (+$earned/$maxPts pts).",
                    "${best.name} detected (+$earned/$maxPts pts)."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Cuentas con ${best.name} (+$earned/$maxPts pts) para proteger copias y archivos con cifrado o control local.",
                    "You have ${best.name} (+$earned/$maxPts pts) to protect backups and files with encryption or local control."
                ),
                category = CheckCategory.ENCRYPTED_STORAGE,
                rank = UserRank.VIGILANTE,
                pointsWeight = maxPts,
                earnedPoints = earned,
                remedyAction = RemedyAction.None,
                education = education,
                recommendedApps = evaluated
            )
        } else {
            SecurityCheck(
                id = checkId,
                title = trSync("Nube Cifrada / Respaldo Local", "Encrypted Cloud / Local Backup"),
                shortDescription = trSync(
                    "Sin almacenamiento cifrado E2EE detectado (0/$maxPts pts).",
                    "No E2EE encrypted storage detected (0/$maxPts pts)."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "No se detectaron herramientas de almacenamiento cifrado o sincronización P2P (Cryptomator, Syncthing, Proton Drive o Nextcloud).",
                    "No encrypted storage or P2P sync tools were detected (Cryptomator, Syncthing, Proton Drive, or Nextcloud)."
                ),
                category = CheckCategory.ENCRYPTED_STORAGE,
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
