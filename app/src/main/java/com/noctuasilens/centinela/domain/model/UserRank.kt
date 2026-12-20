package com.noctuasilens.centinela.domain.model

import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync

/**
 * Representa los 5 rangos progresivos de aprendizaje y hardening en Centinela.
 */
enum class UserRank(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val focusDescription: String,
    val benchmarkAheadPercent: Int
) {
    POLLUELO(
        levelNumber = 1,
        title = "Polluelo",
        subtitle = "Primeros Pasos",
        focusDescription = "Higiene digital básica y protección del dispositivo físico.",
        benchmarkAheadPercent = 55
    ),
    APRENDIZ(
        levelNumber = 2,
        title = "Aprendiz",
        subtitle = "Navegación y Privacidad",
        focusDescription = "Reducción de la huella digital y protección contra rastreadores.",
        benchmarkAheadPercent = 82
    ),
    VIGILANTE(
        levelNumber = 3,
        title = "Vigilante",
        subtitle = "Datos y Redes",
        focusDescription = "Cifrado en tránsito, respaldos y robustez en redes domésticas.",
        benchmarkAheadPercent = 91
    ),
    CENTINELA(
        levelNumber = 4,
        title = "Centinela",
        subtitle = "Hardening Avanzado",
        focusDescription = "Minimización de la superficie de ataque y soberanía digital.",
        benchmarkAheadPercent = 97
    ),
    GRAN_BUHO(
        levelNumber = 5,
        title = "Gran Búho",
        subtitle = "Cultura y Mentoría",
        focusDescription = "Concienciación comunitaria y respuesta ante incidentes.",
        benchmarkAheadPercent = 99
    );

    fun localizedTitle(lang: AppLanguage = AppLocale.current): String = when (this) {
        POLLUELO -> trSync("Polluelo", "Owlet", lang)
        APRENDIZ -> trSync("Aprendiz", "Apprentice", lang)
        VIGILANTE -> trSync("Vigilante", "Watchman", lang)
        CENTINELA -> trSync("Centinela", "Sentinel", lang)
        GRAN_BUHO -> trSync("Gran Búho", "Grand Owl", lang)
    }

    fun localizedSubtitle(lang: AppLanguage = AppLocale.current): String = when (this) {
        POLLUELO -> trSync("Primeros Pasos", "First Steps", lang)
        APRENDIZ -> trSync("Navegación y Privacidad", "Browsing & Privacy", lang)
        VIGILANTE -> trSync("Datos y Redes", "Data & Networks", lang)
        CENTINELA -> trSync("Hardening Avanzado", "Advanced Hardening", lang)
        GRAN_BUHO -> trSync("Cultura y Mentoría", "Culture & Mentorship", lang)
    }

    fun localizedFocusDescription(lang: AppLanguage = AppLocale.current): String = when (this) {
        POLLUELO -> trSync(
            "Higiene digital básica y protección del dispositivo físico.",
            "Basic digital hygiene and physical device protection.",
            lang
        )
        APRENDIZ -> trSync(
            "Reducción de la huella digital y protección contra rastreadores.",
            "Reducing your digital footprint and blocking trackers.",
            lang
        )
        VIGILANTE -> trSync(
            "Cifrado en tránsito, respaldos y robustez en redes domésticas.",
            "Encryption in transit, backups, and home network hardening.",
            lang
        )
        CENTINELA -> trSync(
            "Minimización de la superficie de ataque y soberanía digital.",
            "Minimizing attack surface and achieving digital sovereignty.",
            lang
        )
        GRAN_BUHO -> trSync(
            "Concienciación comunitaria y respuesta ante incidentes.",
            "Community awareness and incident response.",
            lang
        )
    }

    companion object {
        fun fromLevel(level: Int): UserRank = entries.find { it.levelNumber == level } ?: POLLUELO
    }
}

data class GlobalStanding(
    val aheadOfPercent: Int,
    val topPercent: Int,
    val summary: String
)

/**
 * Calcula una estimación realista de en qué percentil mundial de higiene digital se encuentra
 * el dispositivo según las prácticas verificadas (la mayoría de usuarios no configura DNS cifrado,
 * gestores de contraseñas dedicados ni audita permisos).
 */
fun calculateGlobalStanding(
    report: AuditReport?,
    lang: AppLanguage = AppLocale.current
): GlobalStanding {
    if (report == null || report.totalChecks == 0) {
        return GlobalStanding(
            aheadOfPercent = 20,
            topPercent = 80,
            summary = trSync(
                "Completa tu primera auditoría para calcular tu posición frente al promedio mundial.",
                "Complete your first audit to calculate your standing compared to the global average.",
                lang
            )
        )
    }

    val pollueloChecks = report.checks.filter { it.rank == UserRank.POLLUELO }
    val aprendizChecks = report.checks.filter { it.rank == UserRank.APRENDIZ }
    val vigilanteChecks = report.checks.filter { it.rank == UserRank.VIGILANTE }
    val centinelaChecks = report.checks.filter { it.rank == UserRank.CENTINELA }
    val granBuhoChecks = report.checks.filter { it.rank == UserRank.GRAN_BUHO }

    val pollueloRatio = if (pollueloChecks.isEmpty()) 0f else {
        pollueloChecks.count { it.status == CheckStatus.SECURE }.toFloat() / pollueloChecks.size
    }
    val aprendizRatio = if (aprendizChecks.isEmpty()) 0f else {
        aprendizChecks.count { it.status == CheckStatus.SECURE }.toFloat() / aprendizChecks.size
    }
    val vigilanteRatio = if (vigilanteChecks.isEmpty()) 0f else {
        vigilanteChecks.count { it.status == CheckStatus.SECURE }.toFloat() / vigilanteChecks.size
    }
    val centinelaRatio = if (centinelaChecks.isEmpty()) 0f else {
        centinelaChecks.count { it.status == CheckStatus.SECURE }.toFloat() / centinelaChecks.size
    }
    val granBuhoRatio = if (granBuhoChecks.isEmpty()) 0f else {
        granBuhoChecks.count { it.status == CheckStatus.SECURE }.toFloat() / granBuhoChecks.size
    }

    // Escala progresiva completa (5 niveles) hasta 99% (Top 1% mundial)
    val ahead = (15 + (pollueloRatio * 36f) + (aprendizRatio * 23f) + (vigilanteRatio * 12f) + (centinelaRatio * 8f) + (granBuhoRatio * 5f))
        .toInt()
        .coerceIn(15, 99)
    val top = (100 - ahead).coerceAtLeast(1)

    val summary = when {
        ahead >= 98 -> trSync(
            "Nivel Gran Búho (Top 1%): referencia en higiene digital, defensa activa y cultura preventiva.",
            "Grand Owl level (Top 1%): benchmark in digital hygiene, active defense, and prevention culture.",
            lang
        )
        ahead >= 92 -> trSync(
            "Nivel Centinela: tu dispositivo cuenta con un hardening avanzado digno del Top 5% mundial.",
            "Sentinel level: your device features advanced hardening worthy of the global Top 5%.",
            lang
        )
        ahead >= 84 -> trSync(
            "Nivel élite: proteges tu dispositivo, red, contraseñas, 2FA y fuentes de instalación.",
            "Elite level: you protect your device, network, passwords, 2FA, and installation sources.",
            lang
        )
        ahead >= 70 -> trSync(
            "Perteneces a la minoría que protege activamente su red, credenciales y permisos.",
            "You belong to the minority actively protecting their network, credentials, and permissions.",
            lang
        )
        ahead >= 50 -> trSync(
            "Ya superas a la mayoría en higiene básica. Completa Aprendiz y Vigilante para entrar al Top 10%.",
            "You already outperform most users in basic hygiene. Complete Apprentice and Watchman to reach the Top 10%.",
            lang
        )
        else -> trSync(
            "Cada verificación completada reduce tu exposición y te coloca por delante del promedio global.",
            "Every completed check reduces your exposure and moves you ahead of the global average.",
            lang
        )
    }

    return GlobalStanding(
        aheadOfPercent = ahead,
        topPercent = top,
        summary = summary
    )
}
