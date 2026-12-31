package com.noctuasilens.centinela.core.security.auditors

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.storage.StorageManager
import android.provider.Settings
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.core.security.SecurityAuditor
import com.noctuasilens.centinela.domain.model.CheckCategory
import com.noctuasilens.centinela.domain.model.CheckEducation
import com.noctuasilens.centinela.domain.model.CheckStatus
import com.noctuasilens.centinela.domain.model.RemedyAction
import com.noctuasilens.centinela.domain.model.SecurityCheck
import com.noctuasilens.centinela.domain.model.UserRank

/**
 * Diagnóstico: Cifrado de Almacenamiento
 * Componente SDK: StorageManager.isEncrypted / DevicePolicyManager
 * Criterio: Confirma que el almacenamiento interno cuenta con cifrado activo (FBE o FDE).
 */
class StorageEncryptionAuditor : SecurityAuditor {
    override val checkId: String = "storage_encryption"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "El cifrado basado en archivos (FBE) protege tus datos incluso si alguien extrae la memoria física del teléfono o intenta leerla por un puerto de recuperación sin tu clave.",
            "File-Based Encryption (FBE) protects your data even if someone physically extracts the phone's storage chip or attempts to read it via a recovery interface without your key."
        ),
        whatWeCheck = trSync(
            "Centinela verifica el estado real de cifrado mediante StorageManager.isEncrypted y DevicePolicyManager sobre el almacenamiento interno.",
            "Centinela checks the actual encryption status of internal storage using StorageManager.isEncrypted and DevicePolicyManager."
        ),
        stepByStepFix = listOf(
            trSync(
                "Abre los Ajustes de Seguridad del dispositivo.",
                "Open your device's Security Settings."
            ),
            trSync(
                "Busca la sección Cifrado y credenciales (o Más ajustes de seguridad).",
                "Look for Encryption & credentials (or More security settings)."
            ),
            trSync(
                "Asegúrate de tener un PIN o contraseña de bloqueo configurada para proteger las llaves de cifrado.",
                "Make sure you have a lock PIN or password configured to protect the encryption keys."
            ),
            trSync(
                "Si el equipo es antiguo y no cifra por defecto, activa 'Cifrar teléfono' con la batería cargada.",
                "If the device is older and not encrypted by default, enable 'Encrypt phone' with the battery charged."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val storageManagerResult: Boolean? = (context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager)
            ?.let { storageManager ->
                try {
                    storageManager.isEncrypted(context.filesDir)
                } catch (_: Exception) {
                    null
                }
            }

        val dpmStatus: Int? = (context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager)
            ?.let { dpm ->
                try {
                    dpm.storageEncryptionStatus
                } catch (_: Exception) {
                    null
                }
            }

        return when (resolveEncryptionVerdict(storageManagerResult, dpmStatus)) {
            StorageEncryptionVerdict.ENCRYPTED -> SecurityCheck(
                id = checkId,
                title = trSync("Cifrado local", "Local encryption"),
                shortDescription = trSync(
                    "Cifrado de disco (FBE) habilitado en el almacenamiento interno.",
                    "Disk encryption (FBE) enabled on internal storage."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Tus archivos y bases de datos están protegidos contra extracción mediante conexión forense o desmontaje de chip.",
                    "Your files and databases are protected against extraction via forensic connection or chip removal."
                ),
                category = CheckCategory.STORAGE_ENCRYPTION,
                rank = UserRank.POLLUELO,
                pointsWeight = 10,
                remedyAction = RemedyAction.None,
                education = buildEducation()
            )
            StorageEncryptionVerdict.UNENCRYPTED -> SecurityCheck(
                id = checkId,
                title = trSync("Cifrado local", "Local encryption"),
                shortDescription = trSync("Almacenamiento no cifrado.", "Unencrypted storage."),
                status = CheckStatus.DANGER,
                technicalDetails = trSync(
                    "El almacenamiento del dispositivo no se encuentra cifrado. Si se pierde o es robado, los datos pueden leerse directamente.",
                    "Device storage is not encrypted. If lost or stolen, data can be read directly."
                ),
                category = CheckCategory.STORAGE_ENCRYPTION,
                rank = UserRank.POLLUELO,
                pointsWeight = 10,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = trSync("Ajustes de Seguridad", "Security Settings")
                ),
                education = buildEducation()
            )
            StorageEncryptionVerdict.UNVERIFIED -> SecurityCheck(
                id = checkId,
                title = trSync("Cifrado local", "Local encryption"),
                shortDescription = trSync(
                    "No se pudo verificar el cifrado del almacenamiento.",
                    "Could not verify storage encryption status."
                ),
                status = CheckStatus.UNKNOWN,
                technicalDetails = trSync(
                    "El sistema operativo no devolvió un estado concluyente mediante StorageManager ni DevicePolicyManager. Revisa manualmente el apartado de Cifrado en Ajustes de Seguridad.",
                    "The operating system did not return a conclusive status from StorageManager or DevicePolicyManager. Please verify Encryption manually in Security Settings."
                ),
                category = CheckCategory.STORAGE_ENCRYPTION,
                rank = UserRank.POLLUELO,
                pointsWeight = 10,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_SECURITY_SETTINGS,
                    label = trSync("Ajustes de Seguridad", "Security Settings")
                ),
                education = buildEducation()
            )
        }
    }
}

internal enum class StorageEncryptionVerdict {
    ENCRYPTED,
    UNENCRYPTED,
    UNVERIFIED
}

internal fun resolveEncryptionVerdict(
    storageManagerResult: Boolean?,
    dpmStatus: Int?
): StorageEncryptionVerdict {
    if (storageManagerResult == true) return StorageEncryptionVerdict.ENCRYPTED
    val dpmEncrypted = dpmStatus == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE ||
        dpmStatus == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY ||
        dpmStatus == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER
    if (dpmEncrypted) return StorageEncryptionVerdict.ENCRYPTED
    if (storageManagerResult == false || dpmStatus == DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE) {
        return StorageEncryptionVerdict.UNENCRYPTED
    }
    return StorageEncryptionVerdict.UNVERIFIED
}
