package com.noctuasilens.centinela.core.security

import android.content.Context
import com.noctuasilens.centinela.core.security.auditors.AccessibilityGuardAuditor
import com.noctuasilens.centinela.core.security.auditors.AdbAuditor
import com.noctuasilens.centinela.core.security.auditors.AuditStreakAuditor
import com.noctuasilens.centinela.core.security.auditors.AuthenticatorAppAuditor
import com.noctuasilens.centinela.core.security.auditors.AutoLockTimeoutAuditor
import com.noctuasilens.centinela.core.security.auditors.BuildSignatureAuditor
import com.noctuasilens.centinela.core.security.auditors.EncryptedStorageAuditor
import com.noctuasilens.centinela.core.security.auditors.HardwareKeystoreAuditor
import com.noctuasilens.centinela.core.security.auditors.LockscreenPrivacyAuditor
import com.noctuasilens.centinela.core.security.auditors.PasswordManagerAuditor
import com.noctuasilens.centinela.core.security.auditors.PrivateBrowserAuditor
import com.noctuasilens.centinela.core.security.auditors.PrivateDnsAuditor
import com.noctuasilens.centinela.core.security.auditors.PrivateKeyboardAuditor
import com.noctuasilens.centinela.core.security.auditors.ScreenLockAuditor
import com.noctuasilens.centinela.core.security.auditors.SecurityPatchAuditor
import com.noctuasilens.centinela.core.security.auditors.SecurityPatchFreshnessAuditor
import com.noctuasilens.centinela.core.security.auditors.SensitivePermissionsAuditor
import com.noctuasilens.centinela.core.security.auditors.StorageEncryptionAuditor
import com.noctuasilens.centinela.core.security.auditors.SystemIntegrityAuditor
import com.noctuasilens.centinela.core.security.auditors.UnknownSourcesAuditor
import com.noctuasilens.centinela.core.security.auditors.VpnTunnelAuditor
import com.noctuasilens.centinela.core.security.auditors.WirelessSurfaceAuditor
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

/**
 * Motor central de auditoría on-device.
 * Orquesta los 22 chequeos nativos y calcula el rango mediante puntuación global ponderada por riesgo.
 */
class AuditEngine(
    private val auditors: List<SecurityAuditor> = listOf(
        // Nivel 1: Polluelo (Higiene física y base del dispositivo)
        ScreenLockAuditor(),
        StorageEncryptionAuditor(),
        AdbAuditor(),
        SecurityPatchAuditor(),
        AutoLockTimeoutAuditor(),
        // Nivel 2: Aprendiz (Navegación, teclado, permisos y credenciales)
        PrivateDnsAuditor(),
        PrivateBrowserAuditor(),
        PrivateKeyboardAuditor(),
        SensitivePermissionsAuditor(),
        PasswordManagerAuditor(),
        // Nivel 3: Vigilante (Tránsito, 2FA, almacenamiento cifrado, instalación y cadencia de parche)
        VpnTunnelAuditor(),
        AuthenticatorAppAuditor(),
        EncryptedStorageAuditor(),
        UnknownSourcesAuditor(),
        SecurityPatchFreshnessAuditor(),
        // Nivel 4: Centinela (Integridad, hardware criptográfico, firma y superficie de ataque)
        SystemIntegrityAuditor(),
        HardwareKeystoreAuditor(),
        BuildSignatureAuditor(),
        LockscreenPrivacyAuditor(),
        WirelessSurfaceAuditor(),
        // Nivel 5: Gran Búho (Anti-spyware avanzado y hábito continuo)
        AccessibilityGuardAuditor(),
        AuditStreakAuditor()
    )
) {
    suspend fun audit(context: Context): AuditReport =
        withContext(Dispatchers.IO) {
            val checks = auditors
                .map { auditor -> async { auditor.audit(context) } }
                .awaitAll()

            val currentRank = resolveRank(checks)

            AuditReport(
                rank = currentRank,
                checks = checks
            )
        }

    companion object {
        fun calculateWeightedScore(checks: List<SecurityCheck>): Int {
            if (checks.isEmpty()) return 0
            val maxPts = checks.sumOf { it.pointsWeight.coerceAtLeast(1) }
            if (maxPts == 0) return 0
            val earnedPts = checks.sumOf { it.resolvedEarnedPoints }
            return ((earnedPts.toDouble() / maxPts) * 100).toInt()
        }

        fun requiredScoreForRank(rank: UserRank): Int = when (rank) {
            UserRank.POLLUELO -> 25
            UserRank.APRENDIZ -> 45
            UserRank.VIGILANTE -> 65
            UserRank.CENTINELA -> 82
            UserRank.GRAN_BUHO -> 98
        }

        /**
         * Nivel más alto conquistado según puntuación ponderada por impacto/riesgo:
         * ningún ajuste aislado de bajo peso en niveles iniciales bloquea injustamente al usuario,
         * mientras que Gran Búho exige excelencia casi total (>= 98%).
         */
        fun resolveCompletedRankLevel(checks: List<SecurityCheck>): Int {
            if (checks.isEmpty()) return 0
            val score = calculateWeightedScore(checks)
            return when {
                score >= requiredScoreForRank(UserRank.GRAN_BUHO) -> 5
                score >= requiredScoreForRank(UserRank.CENTINELA) -> 4
                score >= requiredScoreForRank(UserRank.VIGILANTE) -> 3
                score >= requiredScoreForRank(UserRank.APRENDIZ) -> 2
                score >= requiredScoreForRank(UserRank.POLLUELO) -> 1
                else -> 0
            }
        }

        /**
         * Rango activo en el que el usuario se encuentra trabajando actualmente.
         */
        fun resolveRank(checks: List<SecurityCheck>): UserRank {
            return when (resolveCompletedRankLevel(checks)) {
                5, 4 -> UserRank.GRAN_BUHO
                3 -> UserRank.CENTINELA
                2 -> UserRank.VIGILANTE
                1 -> UserRank.APRENDIZ
                else -> UserRank.POLLUELO
            }
        }
    }
}
