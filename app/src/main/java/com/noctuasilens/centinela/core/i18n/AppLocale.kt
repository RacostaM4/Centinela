package com.noctuasilens.centinela.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String
) {
    SPANISH("es", "Español"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage? =
            entries.find { it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true) }

        fun systemDefault(): AppLanguage =
            if (Locale.getDefault().language.equals("en", ignoreCase = true)) ENGLISH else SPANISH
    }
}

object AppLocale {
    @Volatile
    var current: AppLanguage = AppLanguage.SPANISH
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.SPANISH }

@Composable
fun tr(es: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.ENGLISH) en else es

fun trSync(es: String, en: String, lang: AppLanguage = AppLocale.current): String =
    if (lang == AppLanguage.ENGLISH) en else es
