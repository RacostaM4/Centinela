package com.noctuasilens.centinela.core.security.auditors

import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageAndUnknownSourcesVerdictTest {

    @Test
    fun resolveEncryptionVerdict_storageManagerTrue_returnsEncrypted() {
        assertEquals(
            StorageEncryptionVerdict.ENCRYPTED,
            resolveEncryptionVerdict(storageManagerResult = true, dpmStatus = null)
        )
        assertEquals(
            StorageEncryptionVerdict.ENCRYPTED,
            resolveEncryptionVerdict(
                storageManagerResult = true,
                dpmStatus = DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE
            )
        )
    }

    @Test
    fun resolveEncryptionVerdict_dpmActiveVariants_returnsEncrypted() {
        assertEquals(
            StorageEncryptionVerdict.ENCRYPTED,
            resolveEncryptionVerdict(null, DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE)
        )
        assertEquals(
            StorageEncryptionVerdict.ENCRYPTED,
            resolveEncryptionVerdict(false, DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY)
        )
        assertEquals(
            StorageEncryptionVerdict.ENCRYPTED,
            resolveEncryptionVerdict(null, DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER)
        )
    }

    @Test
    fun resolveEncryptionVerdict_bothUnavailable_returnsUnverified() {
        assertEquals(
            StorageEncryptionVerdict.UNVERIFIED,
            resolveEncryptionVerdict(storageManagerResult = null, dpmStatus = null)
        )
    }

    @Test
    fun resolveEncryptionVerdict_dpmUnsupportedAndStorageNull_returnsUnverified() {
        assertEquals(
            StorageEncryptionVerdict.UNVERIFIED,
            resolveEncryptionVerdict(
                storageManagerResult = null,
                dpmStatus = DevicePolicyManager.ENCRYPTION_STATUS_UNSUPPORTED
            )
        )
    }

    @Test
    fun resolveEncryptionVerdict_storageManagerFalse_returnsUnencrypted() {
        assertEquals(
            StorageEncryptionVerdict.UNENCRYPTED,
            resolveEncryptionVerdict(storageManagerResult = false, dpmStatus = null)
        )
    }

    @Test
    fun resolveEncryptionVerdict_dpmInactive_returnsUnencrypted() {
        assertEquals(
            StorageEncryptionVerdict.UNENCRYPTED,
            resolveEncryptionVerdict(
                storageManagerResult = null,
                dpmStatus = DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE
            )
        )
    }

    @Test
    fun resolveInstallAppOpAllowed_modeAllowed_returnsTrueRegardlessOfManifest() {
        assertTrue(resolveInstallAppOpAllowed(AppOpsManager.MODE_ALLOWED, manifestGranted = false))
        assertTrue(resolveInstallAppOpAllowed(AppOpsManager.MODE_ALLOWED, manifestGranted = true))
    }

    @Test
    fun resolveInstallAppOpAllowed_modeForeground_returnsTrue() {
        assertTrue(resolveInstallAppOpAllowed(AppOpsManager.MODE_FOREGROUND, manifestGranted = false))
    }

    @Test
    fun resolveInstallAppOpAllowed_modeIgnoredOrErrored_returnsFalseEvenIfManifestGranted() {
        assertFalse(resolveInstallAppOpAllowed(AppOpsManager.MODE_IGNORED, manifestGranted = true))
        assertFalse(resolveInstallAppOpAllowed(AppOpsManager.MODE_ERRORED, manifestGranted = true))
    }

    @Test
    fun resolveInstallAppOpAllowed_modeDefault_fallsBackToManifestFlag() {
        assertTrue(resolveInstallAppOpAllowed(AppOpsManager.MODE_DEFAULT, manifestGranted = true))
        assertFalse(resolveInstallAppOpAllowed(AppOpsManager.MODE_DEFAULT, manifestGranted = false))
    }
}
