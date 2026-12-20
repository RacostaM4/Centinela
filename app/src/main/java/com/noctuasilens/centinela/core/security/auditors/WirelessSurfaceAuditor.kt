package com.noctuasilens.centinela.core.security.auditors

import android.content.Context
import android.nfc.NfcAdapter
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
 * Diagnóstico (Nivel Centinela): Superficie Inalámbrica (Bluetooth y NFC)
 * Minimización de la superficie de ataque física y rastreo por balizas BLE/NFC.
 */
class WirelessSurfaceAuditor : SecurityAuditor {
    override val checkId: String = "wireless_surface"

    private fun buildEducation(): CheckEducation = CheckEducation(
        whyItMatters = trSync(
            "Mantener Bluetooth y NFC activos de forma permanente cuando no los necesitas amplía la superficie de ataque de proximidad (exploits de pila Bluetooth, rastreo pasivo por balizas BLE en comercios o interacciones NFC no deseadas).",
            "Keeping Bluetooth and NFC permanently enabled when you don't need them widens your proximity attack surface (Bluetooth stack exploits, passive tracking via BLE beacons in stores, or unintended NFC interactions)."
        ),
        whatWeCheck = trSync(
            "Centinela consulta el estado local de Bluetooth (Settings.Global.BLUETOOTH_ON) y NFC (NfcAdapter) sin solicitar permisos invasivos.",
            "Centinela checks the local state of Bluetooth (Settings.Global.BLUETOOTH_ON) and NFC (NfcAdapter) without requesting invasive permissions."
        ),
        stepByStepFix = listOf(
            trSync(
                "Desactiva NFC cuando no vayas a realizar pagos sin contacto ni leer etiquetas.",
                "Turn off NFC when you are not making contactless payments or reading tags."
            ),
            trSync(
                "Apaga Bluetooth cuando no estés usando audífonos o accesorios vinculados.",
                "Turn off Bluetooth when you are not using headphones or paired accessories."
            ),
            trSync(
                "En Ajustes → Ubicación → Servicios de ubicación, desactiva 'Búsqueda de dispositivos Bluetooth' si no lo necesitas.",
                "In Settings → Location → Location services, turn off 'Bluetooth scanning' if you don't need it."
            )
        )
    )

    override suspend fun audit(context: Context): SecurityCheck {
        val education = buildEducation()
        val bluetoothOn = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.BLUETOOTH_ON, 0) == 1
        } catch (_: Exception) {
            false
        }

        val nfcOn = try {
            NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
        } catch (_: Exception) {
            false
        }

        return when {
            !bluetoothOn && !nfcOn -> SecurityCheck(
                id = checkId,
                title = trSync("Superficie Inalámbrica", "Wireless Surface"),
                shortDescription = trSync(
                    "Bluetooth y NFC desactivados.",
                    "Bluetooth and NFC disabled."
                ),
                status = CheckStatus.SECURE,
                technicalDetails = trSync(
                    "Las interfaces de proximidad (Bluetooth y NFC) están apagadas, reduciendo al mínimo la superficie de ataque física y el rastreo pasivo.",
                    "Proximity radios (Bluetooth and NFC) are turned off, minimizing your physical attack surface and passive tracking."
                ),
                category = CheckCategory.WIRELESS_SURFACE,
                rank = UserRank.CENTINELA,
                pointsWeight = 3,
                remedyAction = RemedyAction.None,
                education = education
            )

            bluetoothOn && nfcOn -> SecurityCheck(
                id = checkId,
                title = trSync("Superficie Inalámbrica", "Wireless Surface"),
                shortDescription = trSync(
                    "Bluetooth y NFC activos simultáneamente.",
                    "Both Bluetooth and NFC enabled simultaneously."
                ),
                status = CheckStatus.WARNING,
                technicalDetails = trSync(
                    "Tanto Bluetooth como NFC están encendidos. Apagar los radios de proximidad que no estés usando ahora reduce exposición física y ahorra batería.",
                    "Both Bluetooth and NFC are turned on. Turning off proximity radios you aren't using right now reduces physical exposure and saves battery."
                ),
                category = CheckCategory.WIRELESS_SURFACE,
                rank = UserRank.CENTINELA,
                pointsWeight = 3,
                remedyAction = RemedyAction.OpenSettings(
                    intentAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                    label = trSync("Gestionar Conexiones", "Manage Connections"),
                    fallbackActions = listOf(
                        Settings.ACTION_BLUETOOTH_SETTINGS,
                        Settings.ACTION_NFC_SETTINGS
                    )
                ),
                education = education
            )

            else -> {
                val activeOne = if (bluetoothOn) "Bluetooth" else "NFC"
                SecurityCheck(
                    id = checkId,
                    title = trSync("Superficie Inalámbrica", "Wireless Surface"),
                    shortDescription = trSync(
                        "Superficie controlada (solo $activeOne activo).",
                        "Controlled surface (only $activeOne active)."
                    ),
                    status = CheckStatus.SECURE,
                    technicalDetails = trSync(
                        "Solo $activeOne se encuentra encendido. Recuerda desactivarlo cuando termines de usarlo en espacios públicos.",
                        "Only $activeOne is turned on. Remember to disable it when you finish using it in public spaces."
                    ),
                    category = CheckCategory.WIRELESS_SURFACE,
                    rank = UserRank.CENTINELA,
                    pointsWeight = 3,
                    remedyAction = RemedyAction.None,
                    education = education
                )
            }
        }
    }
}
