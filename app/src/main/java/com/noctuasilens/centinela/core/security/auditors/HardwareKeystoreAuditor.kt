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
import com.noctuasilens.core.crypto.AndroidKeyStoreProvider
import com.noctuasilens.core.crypto.HardwareSecurityTier

/**
 * Pure-JVM evaluation result for [HardwareKeystoreAuditor].
 */
data class HardwareKeystoreEvaluation(
    val status: CheckStatus,
    val earnedPoints: Int,
    val tier: HardwareSecurityTier
)

/**
 * Diagnóstico: Keystore por Hardware (StrongBox / TEE)
 * Componente SDK: AndroidKeyStoreProvider.detectDeviceHardwareTier(context)
 * Criterio: Verifica que las llaves criptográficas del dispositivo cuenten con respaldo de hardware dedicado.
 */
class HardwareKeystoreAuditor : SecurityAuditor {
    override val checkId: String = CHECK_ID

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Un Keystore respaldado por hardware (StrongBox o TEE) impide que un atacante extraiga tus claves de cifrado incluso si obtiene acceso root o lee la memoria flash.",
            "A hardware-backed Keystore (StrongBox or TEE) prevents an attacker from extracting your encryption keys even if they gain root access or read flash storage."
        ),
        whatWeCheck = trSync(
            "Centinela consulta mediante noctua-core si el dispositivo anuncia StrongBox o crea/inspecciona una llave AES-256-GCM en AndroidKeyStore para determinar su nivel (StrongBox, TEE o Software).",
            "Centinela queries via noctua-core whether the device advertises StrongBox or creates/inspects an AES-256-GCM key in AndroidKeyStore to determine its tier (StrongBox, TEE, or Software)."
        ),
        stepByStepFix = listOf(
            trSync(
                "Asegúrate de tener un PIN, patrón o contraseña segura activa para proteger el módulo de seguridad.",
                "Ensure you have a strong PIN, pattern, or password enabled to protect the security module."
            ),
            trSync(
                "Mantén el bootloader bloqueado y el firmware oficial actualizado para preservar la integridad del TEE/StrongBox.",
                "Keep the bootloader locked and official firmware updated to preserve TEE/StrongBox integrity."
            ),
            trSync(
                "Si tu equipo solo dispone de Keystore por software, evita almacenar secretos críticos sin una contraseña maestra fuerte.",
                "If your device only offers a software Keystore, avoid storing critical secrets without a strong master passphrase."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val tier = try {
            AndroidKeyStoreProvider.detectDeviceHardwareTier(context)
        } catch (_: Exception) {
            HardwareSecurityTier.UNKNOWN
        }
        val evaluation = evaluateHardwareTier(tier)
        val education = buildEducation()

        return when (evaluation.tier) {
            HardwareSecurityTier.STRONGBOX -> SecurityCheck(
                id = checkId,
                title = trSync("Keystore por Hardware", "Hardware Keystore"),
                shortDescription = trSync(
                    "Chip StrongBox dedicado activo.",
                    "Dedicated StrongBox hardware chip active."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "Tu dispositivo cuenta con un módulo de seguridad dedicado (StrongBox), el nivel más alto de protección física para claves criptográficas en Android.",
                    "Your device includes a dedicated hardware security module (StrongBox), the highest level of physical protection for cryptographic keys on Android."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.None,
                education = education
            )

            HardwareSecurityTier.TEE_HARDWARE -> SecurityCheck(
                id = checkId,
                title = trSync("Keystore por Hardware", "Hardware Keystore"),
                shortDescription = trSync(
                    "Respaldo en entorno seguro (TEE) activo.",
                    "Trusted Execution Environment (TEE) backing active."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "Las llaves AES-256-GCM se protegen dentro del Trusted Execution Environment (TEE) aislado del sistema operativo principal.",
                    "AES-256-GCM keys are protected inside the Trusted Execution Environment (TEE), isolated from the main operating system."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.None,
                education = education
            )

            HardwareSecurityTier.SOFTWARE -> SecurityCheck(
                id = checkId,
                title = trSync("Keystore por Hardware", "Hardware Keystore"),
                shortDescription = trSync(
                    "Keystore respaldado solo por software.",
                    "Keystore backed by software only."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "No se detectó respaldo TEE ni StrongBox. Las claves residen en software, lo que reduce la resistencia ante ataques físicos o con root.",
                    "No TEE or StrongBox backing was detected. Keys reside in software, reducing resistance to physical or root-level attacks."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = trSync("Ajustes de Seguridad", "Security Settings")
                ),
                education = education
            )

            HardwareSecurityTier.UNKNOWN -> SecurityCheck(
                id = checkId,
                title = trSync("Keystore por Hardware", "Hardware Keystore"),
                shortDescription = trSync(
                    "No se pudo verificar el nivel de hardware del Keystore.",
                    "Could not verify the Keystore hardware tier."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "El sistema no reportó información concluyente sobre StrongBox o TEE durante la inspección local.",
                    "The system did not report conclusive StrongBox or TEE information during the local inspection."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = trSync("Ajustes de Seguridad", "Security Settings")
                ),
                education = education
            )
        }
    }

    companion object {
        const val CHECK_ID = "hardware_keystore"
        const val MAX_POINTS = 7

        fun evaluateHardwareTier(tier: HardwareSecurityTier): HardwareKeystoreEvaluation {
            return when (tier) {
                HardwareSecurityTier.STRONGBOX -> HardwareKeystoreEvaluation(
                    status = CheckStatus.SECURE,
                    earnedPoints = MAX_POINTS,
                    tier = tier
                )
                HardwareSecurityTier.TEE_HARDWARE -> HardwareKeystoreEvaluation(
                    status = CheckStatus.SECURE,
                    earnedPoints = MAX_POINTS - 1,
                    tier = tier
                )
                HardwareSecurityTier.SOFTWARE -> HardwareKeystoreEvaluation(
                    status = CheckStatus.WARNING,
                    earnedPoints = 1,
                    tier = tier
                )
                HardwareSecurityTier.UNKNOWN -> HardwareKeystoreEvaluation(
                    status = CheckStatus.UNKNOWN,
                    earnedPoints = 0,
                    tier = tier
                )
            }
        }
    }
}
