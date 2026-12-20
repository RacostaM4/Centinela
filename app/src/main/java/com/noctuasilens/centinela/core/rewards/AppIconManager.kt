package com.noctuasilens.centinela.core.rewards

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync

enum class AppIconOption(
    val aliasSuffix: String,
    val title: String,
    val titleEn: String,
    val description: String,
    val descriptionEn: String
) {
    DEFAULT(
        aliasSuffix = ".LauncherDefault",
        title = "Centinela Oficial",
        titleEn = "Official Centinela",
        description = "Escudo y búho en azul cian sobre marino profundo.",
        descriptionEn = "Cyan shield and owl on deep navy."
    ),
    GOLD(
        aliasSuffix = ".LauncherGold",
        title = "Centinela Gold",
        titleEn = "Centinela Gold",
        description = "Emblema exclusivo en dorado Noctua sobre grafito.",
        descriptionEn = "Exclusive Noctua gold emblem on graphite."
    ),
    DISCREET(
        aliasSuffix = ".LauncherDiscreet",
        title = "Modo Discreto (Notas)",
        titleEn = "Discreet Mode (Notes)",
        description = "Camufla el ícono y el nombre como 'Notas' para privacidad física.",
        descriptionEn = "Disguises the icon and name as 'Notes' for physical privacy."
    );

    fun localizedTitle(lang: AppLanguage = AppLocale.current): String =
        trSync(title, titleEn, lang)

    fun localizedDescription(lang: AppLanguage = AppLocale.current): String =
        trSync(description, descriptionEn, lang)
}

object AppIconManager {

    fun getCurrentIcon(context: Context): AppIconOption {
        val pm = context.packageManager
        for (option in AppIconOption.entries) {
            val component = ComponentName(context.packageName, "${context.packageName}${option.aliasSuffix}")
            val state = pm.getComponentEnabledSetting(component)
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return option
            }
        }
        return AppIconOption.DEFAULT
    }

    fun applyIcon(context: Context, selected: AppIconOption) {
        val pm = context.packageManager
        // Habilita primero el alias nuevo para evitar quedar temporalmente con 0 launchers activos
        val selectedComponent = ComponentName(
            context.packageName,
            "${context.packageName}${selected.aliasSuffix}"
        )
        pm.setComponentEnabledSetting(
            selectedComponent,
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        for (option in AppIconOption.entries) {
            if (option == selected) continue
            val component = ComponentName(
                context.packageName,
                "${context.packageName}${option.aliasSuffix}"
            )
            pm.setComponentEnabledSetting(
                component,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
