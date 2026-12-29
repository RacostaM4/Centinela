package com.noctuasilens.centinela.core.inspector

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkRiskScorerTest {

    @Test
    fun offlineCleanReleaseApk_isLowRisk() {
        val assessment = ApkRiskScorer.evaluate(
            isDebuggable = false,
            requestsInternet = false,
            dangerousPermissions = emptyList(),
            targetSdk = 35,
            certSha256Available = true
        )
        assertEquals(0, assessment.score)
        assertEquals(ApkRiskLevel.LOW, assessment.level)
        assertTrue(assessment.reasonsEs.isNotEmpty())
        assertTrue(assessment.reasonsEn.isNotEmpty())
    }

    @Test
    fun internetWithCameraAndLocation_isMediumRisk() {
        val assessment = ApkRiskScorer.evaluate(
            isDebuggable = false,
            requestsInternet = true,
            dangerousPermissions = listOf(
                "android.permission.CAMERA",
                "android.permission.ACCESS_FINE_LOCATION"
            ),
            targetSdk = 35,
            certSha256Available = true
        )
        // 12 (other dangerous) + 12 (internet + dangerous) = 24
        assertEquals(24, assessment.score)
        assertEquals(ApkRiskLevel.MEDIUM, assessment.level)
    }

    @Test
    fun debuggableWithSmsAndAccessibilityAndInternet_isHighRisk() {
        val assessment = ApkRiskScorer.evaluate(
            isDebuggable = true,
            requestsInternet = true,
            dangerousPermissions = listOf(
                "android.permission.READ_SMS",
                "android.permission.BIND_ACCESSIBILITY_SERVICE"
            ),
            targetSdk = 27,
            certSha256Available = false
        )
        assertEquals(ApkRiskLevel.HIGH, assessment.level)
        assertEquals(100, assessment.score)
    }

    @Test
    fun shortPermissionName_stripsAndroidPrefix() {
        assertEquals(
            "READ_SMS",
            ApkRiskScorer.shortPermissionName("android.permission.READ_SMS")
        )
    }
}
