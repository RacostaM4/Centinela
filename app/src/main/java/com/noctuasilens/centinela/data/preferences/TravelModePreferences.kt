package com.noctuasilens.centinela.data.preferences

import android.content.Context

data class TravelModeItem(
    val id: String,
    val titleEs: String,
    val titleEn: String,
    val subtitleEs: String,
    val subtitleEn: String
)

object TravelModeCatalog {
    val items: List<TravelModeItem> = listOf(
        TravelModeItem(
            id = "disable_biometrics",
            titleEs = "Desactivar biometría temporalmente",
            titleEn = "Temporarily disable biometrics",
            subtitleEs = "Usa solo tu PIN o contraseña fuerte (Modo bloqueo / Lockdown).",
            subtitleEn = "Rely solely on your strong PIN or password (Lockdown mode)."
        ),
        TravelModeItem(
            id = "wireless_off",
            titleEs = "Activar avión o apagar NFC / Bluetooth",
            titleEn = "Enable Airplane mode or disable NFC / Bluetooth",
            subtitleEs = "Reduce la superficie de ataque por proximidad en aeropuertos y aduanas.",
            subtitleEn = "Reduce proximity attack surface at airports and checkpoints."
        ),
        TravelModeItem(
            id = "verify_backup",
            titleEs = "Verificar respaldo cifrado offline",
            titleEn = "Verify encrypted offline backup",
            subtitleEs = "Confirma que tus datos y bóvedas estén respaldados antes de salir.",
            subtitleEn = "Confirm your data and vaults are backed up before departure."
        ),
        TravelModeItem(
            id = "clear_clipboard",
            titleEs = "Limpiar portapapeles sensible",
            titleEn = "Clear sensitive clipboard history",
            subtitleEs = "Borra contraseñas, códigos 2FA y direcciones copiadas recientemente.",
            subtitleEn = "Wipe recently copied passwords, 2FA codes, and addresses."
        ),
        TravelModeItem(
            id = "usb_adb_off",
            titleEs = "Desactivar depuración USB / ADB",
            titleEn = "Disable USB / ADB debugging",
            subtitleEs = "Impide extracción o instalación de comandos por cable en controles o talleres.",
            subtitleEn = "Prevent cable-based extraction or commands at checkpoints or repair shops."
        ),
        TravelModeItem(
            id = "lock_sensitive_apps",
            titleEs = "Cerrar sesiones en apps sensibles",
            titleEn = "Sign out of high-risk apps",
            subtitleEs = "Cierra sesión en banca, correo principal o redes con acceso crítico.",
            subtitleEn = "Sign out of banking, primary email, or high-privilege accounts."
        ),
        TravelModeItem(
            id = "recovery_codes",
            titleEs = "Guardar códigos de recuperación aparte",
            titleEn = "Store recovery codes separately",
            subtitleEs = "Conserva tus llaves 2FA fuera del teléfono principal durante el viaje.",
            subtitleEn = "Keep your 2FA backup codes separate from your primary phone."
        )
    )
}

class TravelModePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadCheckedIds(): Set<String> =
        prefs.getStringSet(KEY_CHECKED_IDS, emptySet())?.toSet() ?: emptySet()

    fun saveCheckedIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_CHECKED_IDS, ids).apply()
    }

    fun reset() {
        prefs.edit().remove(KEY_CHECKED_IDS).apply()
    }

    private companion object {
        const val PREFS_NAME = "centinela_travel_mode_prefs"
        const val KEY_CHECKED_IDS = "travel_mode_checked_ids"
    }
}
