package com.noctuasilens.centinela.domain.model

import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync
import com.noctuasilens.centinela.data.preferences.ThemeMode

enum class RewardKind {
    THEME,
    WALLPAPER,
    PASSWORD_GENERATOR,
    EMERGENCY_PROTOCOL,
    SHARE_RANK_CARD,
    EXIF_CLEANER,
    APP_ICON_SWITCHER,
    FAMILY_PROTOCOL
}

data class RankReward(
    val id: String,
    val title: String,
    val description: String,
    val requiredRank: UserRank,
    val kind: RewardKind,
    val themeMode: ThemeMode? = null
)

fun rewardsForRank(
    rank: UserRank,
    lang: AppLanguage = AppLocale.current
): List<RankReward> = when (rank) {
    UserRank.POLLUELO -> listOf(
        RankReward(
            id = "share_card_polluelo",
            title = trSync("Tarjeta de Rango · Polluelo", "Rank Card · Owlet", lang),
            description = trSync(
                "Descarga o comparte tu logro y posición mundial sin datos privados.",
                "Download or share your achievement and global standing without private data.",
                lang
            ),
            requiredRank = UserRank.POLLUELO,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "wallpaper_polluelo",
            title = trSync("Fondo de pantalla AMOLED · Polluelo", "AMOLED Wallpaper · Owlet", lang),
            description = trSync(
                "Guarda el wallpaper minimalista oficial en tu galería.",
                "Save the official minimalist wallpaper to your gallery.",
                lang
            ),
            requiredRank = UserRank.POLLUELO,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.APRENDIZ -> listOf(
        RankReward(
            id = "share_card_aprendiz",
            title = trSync("Tarjeta de Rango · Aprendiz", "Rank Card · Apprentice", lang),
            description = trSync(
                "Descarga o comparte tu insignia y posición mundial.",
                "Download or share your badge and global standing.",
                lang
            ),
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_amoled",
            title = trSync("Tema exclusivo: AMOLED Puro", "Exclusive theme: Pure AMOLED", lang),
            description = trSync(
                "Negro real #000000 para máximo contraste y ahorro OLED.",
                "True #000000 black for maximum contrast and OLED battery savings.",
                lang
            ),
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.AMOLED
        ),
        RankReward(
            id = "tool_password_gen",
            title = trSync("Arsenal: Generador de contraseñas offline", "Arsenal: Offline password generator", lang),
            description = trSync(
                "Crea claves seguras con SecureRandom 100% en tu dispositivo.",
                "Create strong passwords with SecureRandom 100% on your device.",
                lang
            ),
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.PASSWORD_GENERATOR
        ),
        RankReward(
            id = "wallpaper_aprendiz",
            title = trSync("Fondo de pantalla AMOLED · Aprendiz", "AMOLED Wallpaper · Apprentice", lang),
            description = trSync(
                "Emblema evolucionado de Aprendiz en alta resolución.",
                "High-resolution evolved Apprentice emblem.",
                lang
            ),
            requiredRank = UserRank.APRENDIZ,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.VIGILANTE -> listOf(
        RankReward(
            id = "share_card_vigilante",
            title = trSync("Tarjeta de Rango · Vigilante", "Rank Card · Watchman", lang),
            description = trSync(
                "Descarga o comparte tu insignia de Vigilante y posición mundial.",
                "Download or share your Watchman badge and global standing.",
                lang
            ),
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_terminal",
            title = trSync("Tema exclusivo: Terminal Sobrio", "Exclusive theme: Sober Terminal", lang),
            description = trSync(
                "Estética grafito con acentos verde fósforo contenidos.",
                "Graphite aesthetic with restrained phosphor-green accents.",
                lang
            ),
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.TERMINAL
        ),
        RankReward(
            id = "tool_emergency",
            title = trSync("Arsenal: Protocolo ante robo de celular", "Arsenal: Phone theft emergency protocol", lang),
            description = trSync(
                "Checklist táctico de acción inmediata en los primeros 5 minutos.",
                "Tactical immediate-action checklist for the first 5 minutes.",
                lang
            ),
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.EMERGENCY_PROTOCOL
        ),
        RankReward(
            id = "wallpaper_vigilante",
            title = trSync("Fondo de pantalla AMOLED · Vigilante", "AMOLED Wallpaper · Watchman", lang),
            description = trSync(
                "Emblema alado de Vigilante listo para tu pantalla de bloqueo.",
                "Winged Watchman emblem ready for your lock screen.",
                lang
            ),
            requiredRank = UserRank.VIGILANTE,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.CENTINELA -> listOf(
        RankReward(
            id = "share_card_centinela",
            title = trSync("Tarjeta de Rango · Centinela", "Rank Card · Sentinel", lang),
            description = trSync(
                "Descarga o comparte tu insignia de Centinela y posición mundial.",
                "Download or share your Sentinel badge and global standing.",
                lang
            ),
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_gold",
            title = trSync("Tema exclusivo: Noctua Gold", "Exclusive theme: Noctua Gold", lang),
            description = trSync(
                "Grafito profundo con detalles dorados elegantes.",
                "Deep graphite with refined gold accents.",
                lang
            ),
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.NOCTUA_GOLD
        ),
        RankReward(
            id = "tool_exif",
            title = trSync("Arsenal: Limpiador de metadatos EXIF", "Arsenal: EXIF metadata cleaner", lang),
            description = trSync(
                "Elimina ubicación GPS y modelo de cámara antes de compartir fotos.",
                "Strip GPS coordinates and camera model before sharing photos.",
                lang
            ),
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.EXIF_CLEANER
        ),
        RankReward(
            id = "icon_switcher",
            title = trSync("Selector de ícono y Modo Discreto", "App icon switcher & Discreet Mode", lang),
            description = trSync(
                "Cambia el ícono de Centinela a Gold o camúflalo como 'Notas'.",
                "Switch Centinela's icon to Gold or disguise it as 'Notes'.",
                lang
            ),
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.APP_ICON_SWITCHER
        ),
        RankReward(
            id = "wallpaper_centinela",
            title = trSync("Fondo de pantalla AMOLED · Centinela", "AMOLED Wallpaper · Sentinel", lang),
            description = trSync(
                "Emblema acorazado de 4 plumas con marco neón cian.",
                "Armored 4-feather emblem with neon cyan frame.",
                lang
            ),
            requiredRank = UserRank.CENTINELA,
            kind = RewardKind.WALLPAPER
        )
    )

    UserRank.GRAN_BUHO -> listOf(
        RankReward(
            id = "share_card_gran_buho",
            title = trSync("Tarjeta de Rango · Gran Búho", "Rank Card · Grand Owl", lang),
            description = trSync(
                "Descarga o comparte tu insignia suprema · Top 1% Mundial.",
                "Download or share your supreme badge · Global Top 1%.",
                lang
            ),
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.SHARE_RANK_CARD
        ),
        RankReward(
            id = "theme_platinum",
            title = trSync("Tema exclusivo: Platino Monocromo", "Exclusive theme: Monochrome Platinum", lang),
            description = trSync(
                "Paleta élite en carbón y platino reservada al Top 1%.",
                "Elite charcoal and platinum palette reserved for the Top 1%.",
                lang
            ),
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.THEME,
            themeMode = ThemeMode.PLATINUM
        ),
        RankReward(
            id = "family_protocol_gran_buho",
            title = trSync("Mentoría: Protocolo de Contingencia Familiar", "Mentorship: Family Contingency Protocol", lang),
            description = trSync(
                "Guía compartible de 5 reglas para proteger a tu familia contra estafas.",
                "Shareable 5-rule guide to protect your family against scams.",
                lang
            ),
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.FAMILY_PROTOCOL
        ),
        RankReward(
            id = "wallpaper_gran_buho",
            title = trSync("Fondo de pantalla 4K · Gran Búho", "4K Wallpaper · Grand Owl", lang),
            description = trSync(
                "Emblema supremo con 5 plumas laterales y corona de sabiduría.",
                "Supreme emblem with 5 side feathers and crown of wisdom.",
                lang
            ),
            requiredRank = UserRank.GRAN_BUHO,
            kind = RewardKind.WALLPAPER
        )
    )
}
