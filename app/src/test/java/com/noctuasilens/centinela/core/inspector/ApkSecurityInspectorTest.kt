package com.noctuasilens.centinela.core.inspector

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkSecurityInspectorTest {

    @Test
    fun sanitizeDisplayName_nullOrBlank_returnsDefault() {
        assertEquals("app.apk", ApkSecurityInspector.sanitizeDisplayName(null))
        assertEquals("app.apk", ApkSecurityInspector.sanitizeDisplayName(""))
        assertEquals("app.apk", ApkSecurityInspector.sanitizeDisplayName("   \t\n  "))
    }

    @Test
    fun sanitizeDisplayName_stripsPathSeparators() {
        assertEquals("....etcpasswd.apk", ApkSecurityInspector.sanitizeDisplayName("../../etc/passwd.apk"))
        assertEquals("folderapp.apk", ApkSecurityInspector.sanitizeDisplayName("folder\\app.apk"))
    }

    @Test
    fun sanitizeDisplayName_stripsIsoControlChars() {
        assertEquals("safe_app.apk", ApkSecurityInspector.sanitizeDisplayName("safe\u0000_\u0007app\u001F\u007F\u0085.apk"))
    }

    @Test
    fun sanitizeDisplayName_stripsUnicodeBidiOverrides() {
        val bidiAttack = "bank\u202A\u202B\u202C\u202D\u202E\u2066\u2067\u2068\u2069\u200E\u200F.apk"
        assertEquals("bank.apk", ApkSecurityInspector.sanitizeDisplayName(bidiAttack))
    }

    @Test
    fun sanitizeDisplayName_onlyDisallowedChars_returnsDefault() {
        assertEquals("app.apk", ApkSecurityInspector.sanitizeDisplayName("/\\\u202E\u0000\u200F"))
    }

    @Test
    fun sanitizeDisplayName_capsLengthAt120Chars() {
        val longName = "a".repeat(200) + ".apk"
        val sanitized = ApkSecurityInspector.sanitizeDisplayName(longName)
        assertEquals(120, sanitized.length)
        assertEquals("a".repeat(120), sanitized)
    }

    @Test
    fun sanitizeDisplayName_capsAfterFilteringLeadingControlChars() {
        val raw = "\u202E\u0000/".repeat(50) + "b".repeat(130)
        val sanitized = ApkSecurityInspector.sanitizeDisplayName(raw)
        assertEquals(120, sanitized.length)
        assertEquals("b".repeat(120), sanitized)
    }

    @Test
    fun hasSufficientCacheSpace_normalAndBoundaryCases() {
        val mb = 1024L * 1024L
        assertFalse(ApkSecurityInspector.hasSufficientCacheSpace(usableBytes = 26L * mb, estimatedBytes = 10L * mb))
        assertTrue(ApkSecurityInspector.hasSufficientCacheSpace(usableBytes = 26L * mb + 1L, estimatedBytes = 10L * mb))
        assertFalse(ApkSecurityInspector.hasSufficientCacheSpace(usableBytes = 0L, estimatedBytes = 0L))
    }

    @Test
    fun hasSufficientCacheSpace_overflowSafeForHugeEstimate() {
        assertFalse(
            ApkSecurityInspector.hasSufficientCacheSpace(
                usableBytes = Long.MAX_VALUE,
                estimatedBytes = Long.MAX_VALUE - 1L
            )
        )
    }

    @Test
    fun hasSufficientCacheSpace_rejectsNegativeEstimate() {
        assertFalse(
            ApkSecurityInspector.hasSufficientCacheSpace(
                usableBytes = 100L * 1024L * 1024L,
                estimatedBytes = -1L
            )
        )
    }
}
