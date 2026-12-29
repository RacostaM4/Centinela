package com.noctuasilens.centinela.core.inspector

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

    suspend fun inspect(context: Context, uri: Uri): Result<ApkInspectionResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val displayName = resolveDisplayName(context, uri)
                val tempFile = File.createTempFile("centinela_inspect_", ".apk", context.cacheDir)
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
                    val certDigest = extractCertSha256(pkgInfo)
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

    private fun extractCertSha256(pkgInfo: PackageInfo): String? {
        val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = pkgInfo.signingInfo
            val sigs = if (signingInfo?.hasMultipleSigners() == true) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo?.signingCertificateHistory
            }
            sigs?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.signatures?.firstOrNull()?.toByteArray()
        }
        if (certBytes == null || certBytes.isEmpty()) return null
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        return digest.joinToString(":") { "%02X".format(it) }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "app.apk"
    }
}
