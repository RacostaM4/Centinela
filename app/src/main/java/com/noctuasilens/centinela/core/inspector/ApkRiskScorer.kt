package com.noctuasilens.centinela.core.inspector

/**
 * Risk classification computed purely on-device for an inspected APK file.
 */
enum class ApkRiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

/**
 * Snapshot of security-relevant metadata extracted from an APK archive.
 */
data class ApkInspectionResult(
    val fileName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val isDebuggable: Boolean,
    val requestsInternet: Boolean,
    val dangerousPermissions: List<String>,
    val allPermissionsCount: Int,
    val certSha256: String,
    val riskScore: Int,
    val riskLevel: ApkRiskLevel,
    val riskReasonsEs: List<String>,
    val riskReasonsEn: List<String>
)

/**
 * Pure-JVM risk scorer for APK metadata so it can be thoroughly unit tested without Android runtime.
 */
object ApkRiskScorer {

    val DANGEROUS_PERMISSIONS: Set<String> = setOf(
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.SEND_SMS",
        "android.permission.READ_CALL_LOG",
        "android.permission.PROCESS_OUTGOING_CALLS",
        "android.permission.RECORD_AUDIO",
        "android.permission.CAMERA",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION",
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.BIND_ACCESSIBILITY_SERVICE",
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.READ_MEDIA_IMAGES",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.MANAGE_EXTERNAL_STORAGE"
    )

    private val HIGH_RISK_SPECIAL_PERMISSIONS: Set<String> = setOf(
        "android.permission.BIND_ACCESSIBILITY_SERVICE",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.SEND_SMS",
        "android.permission.MANAGE_EXTERNAL_STORAGE"
    )

    data class RiskAssessment(
        val score: Int,
        val level: ApkRiskLevel,
        val reasonsEs: List<String>,
        val reasonsEn: List<String>
    )

    fun evaluate(
        isDebuggable: Boolean,
        requestsInternet: Boolean,
        dangerousPermissions: List<String>,
        targetSdk: Int,
        certSha256Available: Boolean
    ): RiskAssessment {
        var score = 0
        val reasonsEs = mutableListOf<String>()
        val reasonsEn = mutableListOf<String>()

        if (isDebuggable) {
            score += 40
            reasonsEs.add("Compilación con bandera DEBUGGABLE activa (+40)")
            reasonsEn.add("Build has DEBUGGABLE flag enabled (+40)")
        }

        if (!certSha256Available) {
            score += 25
            reasonsEs.add("No se pudo verificar el certificado de firma (+25)")
            reasonsEn.add("Signing certificate could not be verified (+25)")
        }

        val highSpecial = dangerousPermissions.filter { it in HIGH_RISK_SPECIAL_PERMISSIONS }
        if (highSpecial.isNotEmpty()) {
            val pts = (highSpecial.size * 18).coerceAtMost(45)
            score += pts
            reasonsEs.add("${highSpecial.size} permiso(s) de alto impacto (SMS/Accesibilidad/Instalación) (+$pts)")
            reasonsEn.add("${highSpecial.size} high-impact permission(s) (SMS/Accessibility/Install) (+$pts)")
        }

        val otherDangerousCount = (dangerousPermissions.size - highSpecial.size).coerceAtLeast(0)
        if (otherDangerousCount > 0) {
            val pts = (otherDangerousCount * 6).coerceAtMost(24)
            score += pts
            reasonsEs.add("$otherDangerousCount permiso(s) sensible(s) adicional(es) (+$pts)")
            reasonsEn.add("$otherDangerousCount additional sensitive permission(s) (+$pts)")
        }

        if (requestsInternet && dangerousPermissions.isNotEmpty()) {
            score += 12
            reasonsEs.add("Combina permiso INTERNET con acceso a datos sensibles (+12)")
            reasonsEn.add("Combines INTERNET permission with sensitive data access (+12)")
        } else if (requestsInternet) {
            score += 4
            reasonsEs.add("Solicita acceso a red (INTERNET) (+4)")
            reasonsEn.add("Requests network access (INTERNET) (+4)")
        }

        if (targetSdk in 1..28) {
            score += 18
            reasonsEs.add("targetSdk antiguo (API $targetSdk), omite protecciones modernas (+18)")
            reasonsEn.add("Legacy targetSdk (API $targetSdk), bypasses modern protections (+18)")
        }

        val finalScore = score.coerceIn(0, 100)
        val level = when {
            finalScore >= 50 -> ApkRiskLevel.HIGH
            finalScore >= 20 -> ApkRiskLevel.MEDIUM
            else -> ApkRiskLevel.LOW
        }

        if (reasonsEs.isEmpty()) {
            reasonsEs.add("No se detectaron indicadores críticos de riesgo.")
            reasonsEn.add("No critical risk indicators were detected.")
        }

        return RiskAssessment(
            score = finalScore,
            level = level,
            reasonsEs = reasonsEs,
            reasonsEn = reasonsEn
        )
    }

    fun shortPermissionName(fullPermission: String): String =
        fullPermission.substringAfterLast('.')
}
