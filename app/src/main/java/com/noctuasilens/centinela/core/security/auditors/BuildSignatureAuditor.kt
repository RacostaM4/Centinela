package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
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
 * Pure-JVM evaluation result for [BuildSignatureAuditor].
 */
data class BuildSignatureEvaluation(
    val status: CheckStatus,
    val isReleaseKeys: Boolean,
    val hasSuspiciousFingerprint: Boolean,
    val indicators: List<String>
)

/**
 * Diagnóstico: Firma de Compilación del Sistema (release-keys / fingerprint)
 * Componente SDK: Build.TAGS & Build.FINGERPRINT
 * Criterio: Confirma que la compilación del SO está firmada con claves oficiales de producción.
 */
class BuildSignatureAuditor : SecurityAuditor {
    override val checkId: String = CHECK_ID

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Las compilaciones de Android destinadas a producción se firman con claves privadas del fabricante (release-keys). Una ROM con test-keys, dev-keys o fingerprint de depuración suele ser no oficial o carecer de garantías de Arranque Verificado.",
            "Production Android builds are signed with the manufacturer's private keys (release-keys). A ROM with test-keys, dev-keys, or a debug fingerprint is usually unofficial or lacks Verified Boot guarantees."
        ),
        whatWeCheck = trSync(
            "Centinela analiza localmente Build.TAGS buscando 'release-keys' frente a 'test-keys'/'dev-keys', y revisa Build.FINGERPRINT para descartar perfiles 'userdebug', 'eng' o genéricos.",
            "Centinela inspects Build.TAGS locally for 'release-keys' vs 'test-keys'/'dev-keys', and checks Build.FINGERPRINT to rule out 'userdebug', 'eng', or generic profiles."
        ),
        stepByStepFix = listOf(
            trSync(
                "Verifica en Información del teléfono que la compilación corresponda al canal oficial de tu fabricante.",
                "Verify in About phone that the build belongs to your manufacturer's official channel."
            ),
            trSync(
                "Evita instalar ROMs modificadas de fuentes no verificadas en tu dispositivo principal.",
                "Avoid installing modified ROMs from unverified sources on your primary device."
            ),
            trSync(
                "Si usas un sistema enfocado en privacidad (ej. GrapheneOS), confirma que la firma y Verified Boot sigan activos.",
                "If you use a privacy-focused OS (e.g. GrapheneOS), confirm that signing and Verified Boot remain active."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val tags = Build.TAGS
        val fingerprint = Build.FINGERPRINT
        val evaluation = evaluateBuildSignature(tags = tags, fingerprint = fingerprint)
        val education = buildEducation()

        return when (evaluation.status) {
            CheckStatus.SECURE -> SecurityCheck(
                id = checkId,
                title = trSync("Firma de Compilación", "Build Signature"),
                shortDescription = trSync(
                    "Compilación firmada con release-keys oficiales.",
                    "Build signed with official release-keys."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Build.TAGS reporta 'release-keys' y el fingerprint del sistema no presenta indicadores de depuración ni claves de prueba.",
                    "Build.TAGS reports 'release-keys' and the system fingerprint shows no debug or test-key indicators."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                remedyAction = RemedyAction.None,
                education = education
            )

            CheckStatus.WARNING, CheckStatus.DANGER -> SecurityCheck(
                id = checkId,
                title = trSync("Firma de Compilación", "Build Signature"),
                shortDescription = trSync(
                    "Indicadores de compilación no oficial o de prueba.",
                    "Indicators of unofficial or test build."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "Indicadores detectados en firma/fingerprint: ${evaluation.indicators.joinToString(", ")}.",
                    "Detected signature/fingerprint indicators: ${evaluation.indicators.joinToString(", ")}."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = trSync("Información del Dispositivo", "Device Info")
                ),
                education = education
            )

            CheckStatus.UNKNOWN -> SecurityCheck(
                id = checkId,
                title = trSync("Firma de Compilación", "Build Signature"),
                shortDescription = trSync(
                    "No se pudo determinar la firma de compilación.",
                    "Could not determine build signature."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "El dispositivo no expuso valores estándar en Build.TAGS ni Build.FINGERPRINT.",
                    "The device did not expose standard values in Build.TAGS or Build.FINGERPRINT."
                ),
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.CENTINELA,
                pointsWeight = MAX_POINTS,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = trSync("Información del Dispositivo", "Device Info")
                ),
                education = education
            )
        }
    }

    companion object {
        const val CHECK_ID = "build_signature"
        const val MAX_POINTS = 6

        private val SUSPICIOUS_FINGERPRINT_TOKENS = listOf(
            "test-keys",
            "dev-keys",
            "userdebug",
            ":eng/",
            "generic/"
        )

        fun evaluateBuildSignature(
            tags: String?,
            fingerprint: String?
        ): BuildSignatureEvaluation {
            val normalizedTags = tags?.trim().orEmpty().lowercase()
            val normalizedFp = fingerprint?.trim().orEmpty().lowercase()

            if (normalizedTags.isEmpty() && normalizedFp.isEmpty()) {
                return BuildSignatureEvaluation(
                    status = CheckStatus.UNKNOWN,
                    isReleaseKeys = false,
                    hasSuspiciousFingerprint = false,
                    indicators = emptyList()
                )
            }

            val indicators = mutableListOf<String>()
            val hasTestKeys = normalizedTags.contains("test-keys")
            val hasDevKeys = normalizedTags.contains("dev-keys")
            val isReleaseKeys = normalizedTags.contains("release-keys") && !hasTestKeys && !hasDevKeys

            if (hasTestKeys) indicators.add("test-keys")
            if (hasDevKeys) indicators.add("dev-keys")
            if (!normalizedTags.contains("release-keys") && normalizedTags.isNotEmpty()) {
                indicators.add("missing-release-keys")
            }

            var suspiciousFp = false
            for (token in SUSPICIOUS_FINGERPRINT_TOKENS) {
                if (normalizedFp.contains(token)) {
                    suspiciousFp = true
                    val clean = token.trim(':', '/')
                    if (clean !in indicators) {
                        indicators.add("fingerprint:$clean")
                    }
                }
            }

            val status = when {
                hasTestKeys || hasDevKeys -> CheckStatus.DANGER
                suspiciousFp || (!isReleaseKeys && normalizedTags.isNotEmpty()) -> CheckStatus.WARNING
                isReleaseKeys -> CheckStatus.SECURE
                else -> CheckStatus.UNKNOWN
            }

            return BuildSignatureEvaluation(
                status = status,
                isReleaseKeys = isReleaseKeys,
                hasSuspiciousFingerprint = suspiciousFp,
                indicators = indicators
            )
        }
    }
}
