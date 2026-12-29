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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Pure-JVM evaluation result for [SecurityPatchFreshnessAuditor].
 */
data class PatchFreshnessEvaluation(
    val status: CheckStatus,
    val ageDays: Long?,
    val earnedPoints: Int
)

/**
 * Diagnóstico: Cadencia de Actualización del Parche (<= 45 días óptimo)
 * Componente SDK: Build.VERSION.SECURITY_PATCH
 * Criterio: Evalúa con rigor la frescura mensual del boletín de seguridad frente a la fecha actual.
 */
class SecurityPatchFreshnessAuditor : SecurityAuditor {
    override val checkId: String = CHECK_ID

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Los boletines de seguridad de Android se publican cada 30 días. Aunque un parche de 60–90 días sigue siendo aceptable, mantenerse por debajo de 45 días minimiza la ventana de exposición ante vulnerabilidades recién divulgadas.",
            "Android security bulletins ship every 30 days. While a 60–90 day patch may be acceptable, staying under 45 days minimizes the exposure window to newly disclosed vulnerabilities."
        ),
        whatWeCheck = trSync(
            "Centinela calcula la antigüedad exacta en días de Build.VERSION.SECURITY_PATCH: óptimo ≤ 45 días, intermedio 46–90 días, obsoleto > 90 días.",
            "Centinela calculates the exact age in days of Build.VERSION.SECURITY_PATCH: optimal ≤ 45 days, aging 46–90 days, stale > 90 days."
        ),
        stepByStepFix = listOf(
            trSync(
                "Activa la descarga automática de actualizaciones de seguridad en Ajustes → Sistema.",
                "Enable automatic security update downloads in Settings → System."
            ),
            trSync(
                "Revisa mensualmente las Actualizaciones del sistema de Google Play.",
                "Check Google Play system updates monthly."
            ),
            trSync(
                "Reinicia el dispositivo tras aplicar una actualización para activar el kernel parchado.",
                "Restart the device after applying an update to activate the patched kernel."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val patchString = Build.VERSION.SECURITY_PATCH
        val evaluation = evaluatePatchAgeDays(patchString, LocalDate.now())
        val education = buildEducation()

        return when {
            evaluation.ageDays == null -> SecurityCheck(
                id = checkId,
                title = trSync("Cadencia de Parche Mensual", "Monthly Patch Cadence"),
                shortDescription = trSync(
                    "No se pudo evaluar la antigüedad exacta del parche.",
                    "Could not evaluate exact patch age."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "Build.VERSION.SECURITY_PATCH no contiene una fecha ISO válida (YYYY-MM-DD).",
                    "Build.VERSION.SECURITY_PATCH does not contain a valid ISO date (YYYY-MM-DD)."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.VIGILANTE,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = trSync("Revisar Actualizaciones", "Check Updates")
                ),
                education = education
            )

            evaluation.ageDays < 0L -> SecurityCheck(
                id = checkId,
                title = trSync("Cadencia de Parche Mensual", "Monthly Patch Cadence"),
                shortDescription = trSync(
                    "Fecha del reloj anterior al parche reportado.",
                    "Device clock is behind the reported patch date."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "El parche ($patchString) figura en el futuro respecto al reloj local. Corrige la fecha automática del sistema.",
                    "The patch ($patchString) appears in the future relative to the local clock. Enable automatic system date & time."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.VIGILANTE,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DATE_SETTINGS,
                    label = trSync("Ajustar Fecha y Hora", "Set Date & Time")
                ),
                education = education
            )

            evaluation.ageDays <= OPTIMAL_MAX_DAYS -> SecurityCheck(
                id = checkId,
                title = trSync("Cadencia de Parche Mensual", "Monthly Patch Cadence"),
                shortDescription = trSync(
                    "Al día: ${evaluation.ageDays} días desde el último boletín.",
                    "Up to date: ${evaluation.ageDays} days since latest bulletin."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "Excelente cadencia de actualización ($patchString, hace ${evaluation.ageDays} días). Tu equipo cumple el ciclo mensual recomendado (≤ $OPTIMAL_MAX_DAYS días).",
                    "Excellent update cadence ($patchString, ${evaluation.ageDays} days ago). Your device meets the recommended monthly cycle (≤ $OPTIMAL_MAX_DAYS days)."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.VIGILANTE,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.None,
                education = education
            )

            evaluation.ageDays <= ACCEPTABLE_MAX_DAYS -> SecurityCheck(
                id = checkId,
                title = trSync("Cadencia de Parche Mensual", "Monthly Patch Cadence"),
                shortDescription = trSync(
                    "Envejeciendo: ${evaluation.ageDays} días desde el último parche.",
                    "Aging: ${evaluation.ageDays} days since latest patch."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "El parche ($patchString) tiene ${evaluation.ageDays} días. Se recomienda aplicar el boletín mensual antes de superar los $ACCEPTABLE_MAX_DAYS días.",
                    "The patch ($patchString) is ${evaluation.ageDays} days old. Apply the monthly bulletin before exceeding $ACCEPTABLE_MAX_DAYS days."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.VIGILANTE,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = trSync("Buscar Actualizaciones", "Check for Updates")
                ),
                education = education
            )

            else -> SecurityCheck(
                id = checkId,
                title = trSync("Cadencia de Parche Mensual", "Monthly Patch Cadence"),
                shortDescription = trSync(
                    "Ciclo atrasado: ${evaluation.ageDays} días sin parche nuevo.",
                    "Behind schedule: ${evaluation.ageDays} days without a new patch."
                ),
                status = evaluation.status,
                technicalDetails = trSync(
                    "El último boletín registrado ($patchString) supera los $ACCEPTABLE_MAX_DAYS días de antigüedad (${evaluation.ageDays} días).",
                    "The latest recorded bulletin ($patchString) exceeds $ACCEPTABLE_MAX_DAYS days in age (${evaluation.ageDays} days)."
                ),
                category = CheckCategory.SYSTEM_INTEGRITY,
                rank = UserRank.VIGILANTE,
                pointsWeight = MAX_POINTS,
                earnedPoints = evaluation.earnedPoints,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
                    label = trSync("Buscar Actualizaciones", "Check for Updates")
                ),
                education = education
            )
        }
    }

    companion object {
        const val CHECK_ID = "security_patch_freshness"
        const val MAX_POINTS = 5
        const val OPTIMAL_MAX_DAYS = 45L
        const val ACCEPTABLE_MAX_DAYS = 90L

        fun evaluatePatchAgeDays(
            patchDateString: String?,
            today: LocalDate
        ): PatchFreshnessEvaluation {
            if (patchDateString.isNullOrBlank()) {
                return PatchFreshnessEvaluation(
                    status = CheckStatus.UNKNOWN,
                    ageDays = null,
                    earnedPoints = 0
                )
            }
            return try {
                val parsed = LocalDate.parse(patchDateString.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
                val days = ChronoUnit.DAYS.between(parsed, today)
                when {
                    days < 0L -> PatchFreshnessEvaluation(
                        status = CheckStatus.WARNING,
                        ageDays = days,
                        earnedPoints = 0
                    )
                    days <= OPTIMAL_MAX_DAYS -> PatchFreshnessEvaluation(
                        status = CheckStatus.SECURE,
                        ageDays = days,
                        earnedPoints = MAX_POINTS
                    )
                    days <= ACCEPTABLE_MAX_DAYS -> PatchFreshnessEvaluation(
                        status = CheckStatus.WARNING,
                        ageDays = days,
                        earnedPoints = 2
                    )
                    else -> PatchFreshnessEvaluation(
                        status = CheckStatus.DANGER,
                        ageDays = days,
                        earnedPoints = 0
                    )
                }
            } catch (_: Exception) {
                PatchFreshnessEvaluation(
                    status = CheckStatus.UNKNOWN,
                    ageDays = null,
                    earnedPoints = 0
                )
            }
        }
    }
}
