package com.noctuasilens.centinela.core.inspector

import android.content.ContentResolver
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * Fully offline APK security inspector.
 * Copies the user-selected SAF URI into a temporary cache file, parses metadata and signing
 * certificate SHA-256 locally via [PackageManager.getPackageArchiveInfo], and always deletes
 * the temp file in a `finally` block.
 */
object ApkSecurityInspector {

    private const val INTERNET_PERMISSION = "android.permission.INTERNET"
    private const val MAX_APK_BYTES = 500L * 1024L * 1024L // 500 MB safety cap
    private const val MIN_FREE_SPACE_BUFFER_BYTES = 16L * 1024L * 1024L // 16 MB safety margin
    private const val STALE_TEMP_MAX_AGE_MS = 60L * 60L * 1000L // 1 hour
    private const val MAX_DISPLAY_NAME_LENGTH = 120
    private const val TEMP_PREFIX = "centinela_inspect_"
    private const val TEMP_SUFFIX = ".apk"

    suspend fun inspect(context: Context, uri: Uri): Result<ApkInspectionResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(uri.scheme == ContentResolver.SCHEME_CONTENT) {
                    "Only content:// URIs are supported for APK inspection"
                }

                sweepStaleTempApks(context.cacheDir)

                val estimatedBytes = resolveEstimatedSize(context, uri)
                require(estimatedBytes <= MAX_APK_BYTES) {
                    "Selected APK exceeds maximum safe inspection size (500 MB)"
                }
                require(hasSufficientCacheSpace(context.cacheDir.usableSpace, estimatedBytes)) {
                    "Insufficient cache storage to inspect selected APK safely"
                }

                val displayName = resolveDisplayName(context, uri)
                val tempFile = File.createTempFile(TEMP_PREFIX, TEMP_SUFFIX, context.cacheDir)
                try {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: error("Unable to open selected APK stream")
                    input.use { src ->
                        tempFile.outputStream().use { dst ->
                            val buffer = ByteArray(16 * 1024)
                            var total = 0L
                            while (true) {
                                val read = src.read(buffer)
                                if (read == -1) break
                                total += read
                                require(total <= MAX_APK_BYTES) {
                                    "Selected APK exceeds maximum safe inspection size (500 MB)"
                                }
                                dst.write(buffer, 0, read)
                            }
                        }
                    }

                    val pm = context.packageManager
                    val flags = buildFlags()
                    val pkgInfo = getArchiveInfoCompat(pm, tempFile.absolutePath, flags)
                        ?: error("Invalid or unreadable APK archive")

                    val appInfo = pkgInfo.applicationInfo
                    val requested = pkgInfo.requestedPermissions?.toList().orEmpty()
                    val requestsInternet = requested.contains(INTERNET_PERMISSION)
                    val dangerous = requested.filter { it in ApkRiskScorer.DANGEROUS_PERMISSIONS }
                    val isDebuggable = ((appInfo?.flags ?: 0) and ApplicationInfo.FLAG_DEBUGGABLE) != 0
                    val certDigest = extractCertSha256(pm, tempFile.absolutePath, pkgInfo)
                    val minSdk = appInfo?.minSdkVersion ?: 0
                    val targetSdk = appInfo?.targetSdkVersion ?: 0
                    val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        pkgInfo.longVersionCode
                    } else {
                        @Suppress("DEPRECATION")
                        pkgInfo.versionCode.toLong()
                    }

                    val assessment = ApkRiskScorer.evaluate(
                        isDebuggable = isDebuggable,
                        requestsInternet = requestsInternet,
                        dangerousPermissions = dangerous,
                        targetSdk = targetSdk,
                        certSha256Available = certDigest != null
                    )

                    ApkInspectionResult(
                        fileName = displayName,
                        packageName = pkgInfo.packageName ?: "unknown",
                        versionName = pkgInfo.versionName ?: "—",
                        versionCode = versionCode,
                        minSdk = minSdk,
                        targetSdk = targetSdk,
                        isDebuggable = isDebuggable,
                        requestsInternet = requestsInternet,
                        dangerousPermissions = dangerous.sorted(),
                        allPermissionsCount = requested.size,
                        certSha256 = certDigest ?: "N/A",
                        riskScore = assessment.score,
                        riskLevel = assessment.level,
                        riskReasonsEs = assessment.reasonsEs,
                        riskReasonsEn = assessment.reasonsEn
                    )
                } finally {
                    if (tempFile.exists()) {
                        tempFile.delete()
                    }
                }
            }
        }

    private fun buildFlags(): Int {
        var flags = PackageManager.GET_PERMISSIONS
        flags = flags or if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        return flags
    }

    private fun getArchiveInfoCompat(
        pm: PackageManager,
        archivePath: String,
        flags: Int
    ): PackageInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                archivePath,
                PackageManager.PackageInfoFlags.of(flags.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(archivePath, flags)
        }
    }

    private fun extractCertSha256(
        pm: PackageManager,
        archivePath: String,
        pkgInfo: PackageInfo
    ): String? {
        val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = pkgInfo.signingInfo
            if (signingInfo != null) {
                val sig = if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners?.firstOrNull()
                } else {
                    signingInfo.signingCertificateHistory?.lastOrNull()
                }
                sig?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                val directLegacy = pkgInfo.signatures?.firstOrNull()?.toByteArray()
                directLegacy ?: run {
                    @Suppress("DEPRECATION")
                    val legacyPkgInfo = getArchiveInfoCompat(pm, archivePath, PackageManager.GET_SIGNATURES)
                    @Suppress("DEPRECATION")
                    legacyPkgInfo?.signatures?.firstOrNull()?.toByteArray()
                }
            }
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.signatures?.firstOrNull()?.toByteArray()
        }
        if (certBytes == null || certBytes.isEmpty()) return null
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        return digest.joinToString(":") { "%02X".format(it) }
    }

    internal fun sanitizeDisplayName(raw: String?): String {
        if (raw.isNullOrBlank()) return "app.apk"
        val cleaned = buildString(raw.length.coerceAtMost(MAX_DISPLAY_NAME_LENGTH)) {
            for (ch in raw) {
                if (length >= MAX_DISPLAY_NAME_LENGTH) break
                val isBidi = ch in '\u202A'..'\u202E' ||
                    ch in '\u2066'..'\u2069' ||
                    ch == '\u200E' ||
                    ch == '\u200F'
                val isPathSeparator = ch == '/' || ch == '\\'
                if (ch.isISOControl() || isBidi || isPathSeparator) continue
                append(ch)
            }
        }.trim()
        return cleaned.ifBlank { "app.apk" }
    }

    internal fun hasSufficientCacheSpace(
        usableBytes: Long,
        estimatedBytes: Long,
        bufferBytes: Long = MIN_FREE_SPACE_BUFFER_BYTES
    ): Boolean {
        if (usableBytes <= 0L || estimatedBytes < 0L || bufferBytes < 0L) return false
        val required = try {
            Math.addExact(estimatedBytes, bufferBytes)
        } catch (_: ArithmeticException) {
            return false
        }
        return usableBytes > required
    }

    private fun sweepStaleTempApks(cacheDir: File) {
        val now = System.currentTimeMillis()
        runCatching {
            cacheDir.listFiles { file ->
                file.isFile &&
                    file.name.startsWith(TEMP_PREFIX) &&
                    file.name.endsWith(TEMP_SUFFIX) &&
                    (now - file.lastModified()) > STALE_TEMP_MAX_AGE_MS
            }?.forEach { stale ->
                runCatching { stale.delete() }
            }
        }
    }

    private fun resolveEstimatedSize(context: Context, uri: Uri): Long {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst() && !cursor.isNull(0)) {
                        cursor.getLong(0).coerceAtLeast(0L)
                    } else {
                        0L
                    }
                }
        }.getOrNull() ?: 0L
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        val raw = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
        return sanitizeDisplayName(raw)
    }
}
