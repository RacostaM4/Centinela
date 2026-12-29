package com.noctuasilens.centinela.core.security

import com.noctuasilens.centinela.core.security.auditors.BuildSignatureAuditor
import com.noctuasilens.centinela.core.security.auditors.HardwareKeystoreAuditor
import com.noctuasilens.centinela.core.security.auditors.SecurityPatchFreshnessAuditor
import com.noctuasilens.centinela.domain.model.AuditReport
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank
import com.noctuasilens.core.crypto.HardwareSecurityTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AuditEngineV04Test {

    @Test
    fun auditEngine_hasExactly22UniqueChecks() {
        val checks = (1..22).map { idx ->
            SecurityCheck(
                id = "check_$idx",
                title = "Check $idx",
                shortDescription = "Desc $idx",
                status = if (idx <= 14) CheckStatus.SECURE else CheckStatus.WARNING,
                technicalDetails = "Details $idx",
                category = CheckCategory.OS_INTEGRITY,
                rank = UserRank.POLLUELO,
                pointsWeight = 5
            )
        }
        val report = AuditReport(rank = UserRank.VIGILANTE, checks = checks)
        assertEquals(22, report.totalChecks)
        assertEquals(22, report.passedChecks + report.pendingChecks)
        assertEquals(14, report.passedChecks)
        assertEquals(8, report.pendingChecks)
    }

    @Test
    fun hardwareKeystore_evaluatesAllTiersCorrectly() {
        val strongBox = HardwareKeystoreAuditor.evaluateHardwareTier(HardwareSecurityTier.STRONGBOX)
        assertEquals(CheckStatus.SECURE, strongBox.status)
        assertEquals(HardwareKeystoreAuditor.MAX_POINTS, strongBox.earnedPoints)

        val tee = HardwareKeystoreAuditor.evaluateHardwareTier(HardwareSecurityTier.TEE_HARDWARE)
        assertEquals(CheckStatus.SECURE, tee.status)
        assertEquals(HardwareKeystoreAuditor.MAX_POINTS - 1, tee.earnedPoints)

        val software = HardwareKeystoreAuditor.evaluateHardwareTier(HardwareSecurityTier.SOFTWARE)
        assertEquals(CheckStatus.WARNING, software.status)
        assertEquals(1, software.earnedPoints)

        val unknown = HardwareKeystoreAuditor.evaluateHardwareTier(HardwareSecurityTier.UNKNOWN)
        assertEquals(CheckStatus.UNKNOWN, unknown.status)
        assertEquals(0, unknown.earnedPoints)
    }

    @Test
    fun buildSignature_releaseKeysIsSecure() {
        val result = BuildSignatureAuditor.evaluateBuildSignature(
            tags = "release-keys",
            fingerprint = "google/panther/panther:15/AP3A/123456:user/release-keys"
        )
        assertEquals(CheckStatus.SECURE, result.status)
        assertTrue(result.isReleaseKeys)
        assertFalse(result.hasSuspiciousFingerprint)
        assertTrue(result.indicators.isEmpty())
    }

    @Test
    fun buildSignature_testKeysIsDanger() {
        val result = BuildSignatureAuditor.evaluateBuildSignature(
            tags = "test-keys",
            fingerprint = "custom/rom/device:14/UQ1A/99:userdebug/test-keys"
        )
        assertEquals(CheckStatus.DANGER, result.status)
        assertFalse(result.isReleaseKeys)
        assertTrue(result.hasSuspiciousFingerprint)
        assertTrue("test-keys" in result.indicators)
    }

    @Test
    fun buildSignature_userdebugFingerprintIsWarning() {
        val result = BuildSignatureAuditor.evaluateBuildSignature(
            tags = "release-keys",
            fingerprint = "oem/dev/dev:15/AP3A/1:userdebug/release-keys"
        )
        assertEquals(CheckStatus.WARNING, result.status)
        assertTrue(result.hasSuspiciousFingerprint)
    }

    @Test
    fun buildSignature_blankInputsAreUnknown() {
        val result = BuildSignatureAuditor.evaluateBuildSignature(tags = " ", fingerprint = null)
        assertEquals(CheckStatus.UNKNOWN, result.status)
    }

    @Test
    fun patchFreshness_evaluatesAgeThresholds() {
        val today = LocalDate.of(2026, 12, 29)

        val optimal = SecurityPatchFreshnessAuditor.evaluatePatchAgeDays("2026-12-01", today)
        assertEquals(CheckStatus.SECURE, optimal.status)
        assertEquals(28L, optimal.ageDays)
        assertEquals(SecurityPatchFreshnessAuditor.MAX_POINTS, optimal.earnedPoints)

        val boundaryOptimal = SecurityPatchFreshnessAuditor.evaluatePatchAgeDays("2026-11-14", today)
        assertEquals(CheckStatus.SECURE, boundaryOptimal.status)
        assertEquals(45L, boundaryOptimal.ageDays)

        val aging = SecurityPatchFreshnessAuditor.evaluatePatchAgeDays("2026-10-30", today)
        assertEquals(CheckStatus.WARNING, aging.status)
        assertEquals(60L, aging.ageDays)
        assertEquals(2, aging.earnedPoints)

        val stale = SecurityPatchFreshnessAuditor.evaluatePatchAgeDays("2026-08-01", today)
        assertEquals(CheckStatus.DANGER, stale.status)
        assertEquals(0, stale.earnedPoints)

        val future = SecurityPatchFreshnessAuditor.evaluatePatchAgeDays("2027-01-15", today)
        assertEquals(CheckStatus.WARNING, future.status)
        assertTrue((future.ageDays ?: 0L) < 0L)

        val invalid = SecurityPatchFreshnessAuditor.evaluatePatchAgeDays("not-a-date", today)
        assertEquals(CheckStatus.UNKNOWN, invalid.status)
        assertNull(invalid.ageDays)
    }
}
