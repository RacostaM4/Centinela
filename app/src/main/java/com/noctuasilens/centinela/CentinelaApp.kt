package com.noctuasilens.centinela

import android.app.Application
import android.content.Intent
import com.noctuasilens.core.security.NoctuaShortcutHelper
import com.noctuasilens.core.security.NoctuaShortcutSpec

/**
 * Punto de entrada principal de la aplicación Centinela.
 */
class CentinelaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        publishShortcuts()
    }

    private fun publishShortcuts() {
        val auditIntent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_SHORTCUT_ACTION, ACTION_AUDIT)
        }
        val travelIntent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_SHORTCUT_ACTION, ACTION_TRAVEL_MODE)
        }

        NoctuaShortcutHelper.publishDynamicShortcuts(
            context = this,
            shortcuts = listOf(
                NoctuaShortcutSpec(
                    id = "audit",
                    shortLabel = getString(R.string.shortcut_audit_short),
                    longLabel = getString(R.string.shortcut_audit_long),
                    iconRes = R.drawable.ic_tile_shield,
                    intent = auditIntent
                ),
                NoctuaShortcutSpec(
                    id = "travel_mode",
                    shortLabel = getString(R.string.shortcut_travel_short),
                    longLabel = getString(R.string.shortcut_travel_long),
                    iconRes = R.drawable.ic_tile_shield,
                    intent = travelIntent
                )
            )
        )
    }

    companion object {
        const val EXTRA_SHORTCUT_ACTION = "extra_shortcut_action"
        const val ACTION_AUDIT = "audit"
        const val ACTION_TRAVEL_MODE = "travel_mode"
    }
}
