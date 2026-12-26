package com.noctuasilens.centinela.domain.model

import androidx.compose.runtime.Immutable

/**
 * Reporte global de la auditoría de seguridad con puntuación ponderada por riesgo e impacto.
 */
@Immutable
data class AuditReport(
    val rank: UserRank,
    val checks: List<SecurityCheck>,
    val timestamp: Long = System.currentTimeMillis()
) {
    val totalChecks: Int
        get() = checks.size

    val passedChecks: Int
        get() = checks.count { it.isProtected }

    val pendingChecks: Int
        get() = checks.count { it.isPending }

    val warningChecks: Int
        get() = checks.count { it.status == CheckStatus.WARNING }

    val dangerChecks: Int
        get() = checks.count { it.status == CheckStatus.DANGER }

    val maxPoints: Int
        get() = checks.sumOf { it.pointsWeight.coerceAtLeast(1) }

    val earnedPoints: Int
        get() = checks.sumOf { it.resolvedEarnedPoints }

    /**
     * Puntuación global ponderada (0 a 100) según la criticidad de cada control superado.
     */
    val securityScore: Int
        get() = if (maxPoints == 0) 0 else ((earnedPoints.toDouble() / maxPoints) * 100).toInt()

    /**
     * Indica si se alcanzó el 100% de los puntos disponibles.
     */
    val isRankCompleted: Boolean
        get() = maxPoints > 0 && earnedPoints == maxPoints
}
