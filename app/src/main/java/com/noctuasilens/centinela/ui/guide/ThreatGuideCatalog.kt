package com.noctuasilens.centinela.ui.guide

import androidx.annotation.RawRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.noctuasilens.centinela.R
import com.noctuasilens.centinela.core.i18n.AppLanguage
import com.noctuasilens.centinela.core.i18n.AppLocale
import com.noctuasilens.centinela.core.i18n.trSync

enum class ThreatSeverity(val label: String) {
    CRITICA("Crítico"),
    ALTA("Alto"),
    MEDIA("Medio");

    fun localizedLabel(lang: AppLanguage = AppLocale.current): String = when (this) {
        CRITICA -> trSync("Crítico", "Critical", lang)
        ALTA -> trSync("Alto", "High", lang)
        MEDIA -> trSync("Medio", "Medium", lang)
    }
}

@Immutable
data class ThreatGuideItem(
    val id: String,
    @RawRes val videoResId: Int,
    val title: String,
    val subtitle: String,
    val severity: ThreatSeverity,
    val accentColor: Color,
    val whatIs: String,
    val simpleExample: String,
    val whyItMatters: String,
    val risks: List<String>,
    val howToProtect: List<String>,
    val narrationScript: String
)

object ThreatGuideCatalog {
    val threats: List<ThreatGuideItem> = listOf(
        ThreatGuideItem(
            id = "phishing",
            videoResId = R.raw.threat_phishing,
            title = "Phishing",
            subtitle = "Engaños por mensaje o correo para robarte datos",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFF97316),
            whatIs = "Es un engaño donde alguien se hace pasar por tu banco o una empresa real para que entregues contraseñas o datos en páginas falsas.",
            simpleExample = "Recibes un SMS diciendo que tu paquete tiene un adeudo y te piden entrar a un enlace para pagar con tarjeta en una web clonada.",
            whyItMatters = "Con un solo clic pueden vaciar tus cuentas bancarias, robar tu WhatsApp o usar tu identidad para estafar.",
            risks = listOf(
                "Robo de contraseñas bancarias y acceso a tu dinero.",
                "Secuestro de tus redes sociales, correo y WhatsApp.",
                "Cargos no reconocidos o fraudes usando tu identidad."
            ),
            howToProtect = listOf(
                "Nunca abras enlaces de SMS o correos urgentes; entra directo a la app oficial.",
                "Revisa siempre la dirección web completa antes de escribir cualquier clave.",
                "Activa la verificación en dos pasos en tu banco, correo y redes sociales."
            ),
            narrationScript = "El phishing es un engaño digital donde estafadores fingen ser tu banco o paquetería para robarte datos. Por ejemplo, te llega un mensaje urgente sobre un paquete retenido con un enlace a una página falsa. Si caes en la trampa, en minutos pueden entrar a tu banco, hacer cargos indebidos o secuestrar tu WhatsApp y correo. Para protegerte en Android, desconfía de mensajes con prisa, abre siempre la app oficial directamente y activa la verificación en dos pasos."
        ),
        ThreatGuideItem(
            id = "sim_swapping",
            videoResId = R.raw.threat_sim_swapping,
            title = "SIM Swapping",
            subtitle = "Robo de tu línea celular mediante chip clonado",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFA855F7),
            whatIs = "Es cuando un atacante convence a tu compañía telefónica de pasar tu número a otro chip, quedándose con tus llamadas y SMS.",
            simpleExample = "De repente tu celular se queda sin señal y aparecen mensajes de 'Sin servicio', mientras un ladrón recibe tus códigos bancarios en otro teléfono.",
            whyItMatters = "Quien controla tu número celular recibe los códigos por SMS para cambiar contraseñas de tu banco y apps.",
            risks = listOf(
                "Acceso a tu banca móvil usando códigos de recuperación por SMS.",
                "Cambio de contraseñas en tu correo, WhatsApp y redes sociales.",
                "Pérdida total de señal y control sobre tu línea telefónica."
            ),
            howToProtect = listOf(
                "Cambia el SMS por una app autenticadora para tus códigos de seguridad.",
                "Pon un NIP o contraseña de seguridad directamente con tu operador móvil.",
                "Activa el bloqueo de tarjeta SIM con PIN en los Ajustes de Android."
            ),
            narrationScript = "El SIM swapping ocurre cuando un delincuente engaña a tu telefonía para transferir tu número a su propio chip. De pronto tu teléfono pierde la señal por completo y tus mensajes empiezan a llegarle a él. Con tu línea en sus manos, pueden recibir códigos por SMS, restablecer tus contraseñas y vaciar tus cuentas. Protégete cambiando el SMS por una app autenticadora, solicitando un NIP de bloqueo con tu operador y activando el PIN de tu tarjeta SIM en Android."
        ),
        ThreatGuideItem(
            id = "malware",
            videoResId = R.raw.threat_malware,
            title = "Malware",
            subtitle = "Programas dañinos ocultos en aplicaciones falsas",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Es cualquier programa o aplicación creada para espiarte, mostrar publicidad invasiva, dañar tu teléfono o robar información sin permiso.",
            simpleExample = "Descargas una app gratuita fuera de la tienda oficial para ver partidos, y en secreto empieza a leer tus mensajes y grabar tu pantalla.",
            whyItMatters = "Este programa oculto puede espiar lo que tecleas, robar tus claves bancarias y controlar tu celular a distancia.",
            risks = listOf(
                "Espionaje de contraseñas, mensajes privados y datos bancarios.",
                "Consumo excesivo de batería, datos móviles y lentitud extrema.",
                "Instalación oculta de más virus o suscripciones pagadas sin permiso."
            ),
            howToProtect = listOf(
                "Instala apps solo desde Google Play Store o tiendas confiables verificadas.",
                "Desactiva el permiso para instalar aplicaciones desconocidas en Ajustes.",
                "Mantén activo Google Play Protect y actualiza Android regularmente."
            ),
            narrationScript = "El malware es software malicioso diseñado para infiltrarse en tu teléfono y actuar a escondidas. Suele llegar disfrazado de una app gratuita descargada fuera de la tienda oficial. Una vez instalado, puede espiar todo lo que escribes, robar contraseñas bancarias y tomar el control de tu dispositivo. En Android, descarga aplicaciones únicamente desde tiendas verificadas, desactiva orígenes desconocidos y mantén activo Google Play Protect."
        ),
        ThreatGuideItem(
            id = "ransomware",
            videoResId = R.raw.threat_ransomware,
            title = "Ransomware",
            subtitle = "Secuestro de tus archivos a cambio de rescate",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFF43F5E),
            whatIs = "Es un virus que bloquea tu celular o tus fotos con una clave secreta para que no puedas abrirlos, exigiendo dinero para devolverlos.",
            simpleExample = "Instalas un archivo adjunto sospechoso y aparece una pantalla roja bloqueando tus fotos y documentos, exigiendo un pago para desbloquearlo.",
            whyItMatters = "Puedes perder para siempre recuerdos familiares y documentos importantes, y pagar no garantiza recuperar nada.",
            risks = listOf(
                "Bloqueo total de la pantalla o de tus fotos con una clave secreta.",
                "Pérdida definitiva de fotos, contactos y documentos de trabajo.",
                "Extorsión económica y posible filtración de tu información privada."
            ),
            howToProtect = listOf(
                "Haz copias de seguridad frecuentes de tus fotos y archivos en otro lugar.",
                "Nunca abras archivos APK ni adjuntos enviados por contactos desconocidos.",
                "Mantén tu Android y todas tus aplicaciones actualizadas con parches."
            ),
            narrationScript = "El ransomware es un ataque que secuestra tus fotos, documentos o la pantalla completa de tu teléfono exigiendo dinero para devolverte el acceso. Puedes perder tus recuerdos y archivos de trabajo en segundos, y pagar el rescate nunca garantiza recuperar nada. La mejor defensa en Android es hacer copias de seguridad frecuentes, nunca instalar archivos APK de desconocidos y mantener tu sistema siempre actualizado."
        ),
        ThreatGuideItem(
            id = "apnd",
            videoResId = R.raw.threat_apnd,
            title = "Apps No Deseadas (APND)",
            subtitle = "Apps extra que ralentizan y recopilan tu información",
            severity = ThreatSeverity.MEDIA,
            accentColor = Color(0xFFEAB308),
            whatIs = "Son apps que no pediste o vienen de fábrica y recopilan datos, muestran anuncios o consumen batería sin darte valor real.",
            simpleExample = "Compras un teléfono nuevo y ya trae juegos o limpiadores preinstalados que mandan alertas cada hora y no dejan borrarse.",
            whyItMatters = "Saturar tu equipo con estas apps gasta tu batería, ocupa memoria y expone tus hábitos de uso.",
            risks = listOf(
                "Consumo oculto de batería, datos móviles y espacio.",
                "Recolección excesiva de tus gustos y apps instaladas.",
                "Lentitud general y ventanas molestas en tu pantalla."
            ),
            howToProtect = listOf(
                "Desinstala o inhabilita apps de fábrica que no uses en Ajustes.",
                "Revisa los permisos de apps gratuitas de linterna o limpieza.",
                "Descarga solo desde Google Play y lee reseñas antes de instalar."
            ),
            narrationScript = "Las aplicaciones potencialmente no deseadas, o APND, son programas que llegan sin que los pidas o vienen preinstalados sin aportar valor real. Aunque parezcan inofensivas, consumen batería y datos móviles en segundo plano mientras recopilan tus hábitos. Para protegerte, entra a Ajustes y desinstala o inhabilita las apps que no uses, evita limpiadores milagrosos y revisa siempre las reseñas antes de instalar."
        ),
        ThreatGuideItem(
            id = "adware",
            videoResId = R.raw.threat_adware,
            title = "Adware (Publicidad Invasiva)",
            subtitle = "Anuncios fuera de lugar que invaden tu pantalla",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFF97316),
            whatIs = "Es un programa que lanza anuncios a pantalla completa fuera de la app y abre páginas web por sí solo.",
            simpleExample = "Instalas un editor de fotos gratis y, días después, te salen comerciales de casinos al desbloquear el celular o abrir WhatsApp.",
            whyItMatters = "Muchos anuncios agresivos redirigen a sitios falsos diseñados para robar tus datos o instalar virus.",
            risks = listOf(
                "Redirecciones automáticas a páginas de estafas o suscripciones.",
                "Anuncios continuos que bloquean el uso normal del celular.",
                "Rastreo de tu navegación para crear un perfil comercial."
            ),
            howToProtect = listOf(
                "Identifica la última app instalada y desinstálala de inmediato.",
                "Quita el permiso 'Mostrar sobre otras apps' en Ajustes.",
                "Activa Google Play Protect y bloquea ventanas emergentes en tu navegador."
            ),
            narrationScript = "El adware es publicidad invasiva que aparece a pantalla completa incluso cuando no estás usando la app culpable. No es solo una molestia: muchos de esos anuncios te redirigen a sitios de estafas o suscripciones falsas. Si te ocurre, desinstala la última aplicación que bajaste, revoca el permiso de mostrar sobre otras apps en Ajustes y mantén activo Google Play Protect."
        ),
        ThreatGuideItem(
            id = "monitorizacion",
            videoResId = R.raw.threat_monitorizacion,
            title = "Monitorización y Espionaje",
            subtitle = "Apps ocultas que vigilan tu ubicación y micrófono",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Son programas espía ocultos en tu celular que graban tu micrófono, leen mensajes y envían tu ubicación a otra persona sin aviso.",
            simpleExample = "Alguien toma tu teléfono sin permiso e instala una app disfrazada de calculadora que le avisa dónde estás en tiempo real.",
            whyItMatters = "Vulneran por completo tu intimidad y ponen en riesgo tu seguridad física, tus cuentas y tus conversaciones.",
            risks = listOf(
                "Seguimiento exacto de tu ubicación y rutas diarias.",
                "Escucha oculta del micrófono y acceso a tu cámara.",
                "Lectura de mensajes privados, llamadas y contraseñas."
            ),
            howToProtect = listOf(
                "Vigila los puntos verde o naranja de cámara y micrófono activos.",
                "Revisa en Ajustes qué apps tienen permiso de ubicación y accesibilidad.",
                "Usa una contraseña alfanumérica robusta y nunca la compartas."
            ),
            narrationScript = "La monitorización encubierta o spyware consiste en programas espía escondidos que vigilan tu ubicación, micrófono y mensajes sin avisarte. Esta amenaza destruye tu privacidad y puede comprometer tu seguridad personal. Revisa con frecuencia en Ajustes qué aplicaciones tienen permiso de ubicación o accesibilidad, vigila el punto verde de cámara o micrófono en pantalla y protege tu celular con una contraseña que nadie más conozca."
        ),
        ThreatGuideItem(
            id = "ofuscacion",
            videoResId = R.raw.threat_ofuscacion,
            title = "Ofuscación",
            subtitle = "Código y enlaces disfrazados para ocultar intenciones maliciosas",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFA855F7),
            whatIs = "Es disfrazar el código o los enlaces de una app para que ni tú ni el antivirus noten lo que realmente hace.",
            simpleExample = "Descargas una linterna gratis, pero su código oculto lee tus mensajes usando nombres falsos que confunden al sistema.",
            whyItMatters = "Permite que apps dañinas pasen los filtros de seguridad y actúen en silencio dentro de tu teléfono.",
            risks = listOf(
                "El antivirus no detecta el peligro al analizar la app.",
                "Aceptas permisos riesgosos creyendo que son inofensivos.",
                "Abres enlaces acortados que te llevan a sitios falsos."
            ),
            howToProtect = listOf(
                "Instala apps solo desde Google Play o tiendas verificadas.",
                "Revisa los permisos reales en Ajustes > Aplicaciones.",
                "Activa Play Protect y evita abrir enlaces acortados raros."
            ),
            narrationScript = "La ofuscación consiste en disfrazar el código o los enlaces de una aplicación para ocultar su verdadera intención y evadir filtros de seguridad. Así una app aparentemente inofensiva puede leer tus mensajes o abrir sitios falsos sin levantar sospechas. Para protegerte en Android, instala solo desde tiendas oficiales, revisa los permisos reales de cada app en Ajustes y desconfía de enlaces acortados de desconocidos."
        ),
        ThreatGuideItem(
            id = "fraude_bancario",
            videoResId = R.raw.threat_fraude_bancario,
            title = "Fraude Bancario",
            subtitle = "Pantallas falsas que roban claves y códigos bancarios",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Es un engaño donde apps maliciosas muestran pantallas falsas sobre tu banco para robar tu usuario, clave y códigos.",
            simpleExample = "Abres la app de tu banco y aparece una ventana idéntica pidiendo tu NIP y el código SMS; al escribirlos, los envías al ladrón.",
            whyItMatters = "Con tus claves y códigos de verificación pueden vaciar tu cuenta bancaria en cuestión de minutos.",
            risks = listOf(
                "Robo directo de dinero mediante transferencias no autorizadas.",
                "Captura de contraseñas, NIP y códigos de un solo uso.",
                "Bloqueo o pérdida de control de tu banca móvil."
            ),
            howToProtect = listOf(
                "Niega el permiso de Accesibilidad y superposición a apps ajenas.",
                "Nunca instales archivos APK enviados por mensaje o correo.",
                "Usa biometría y desactiva códigos SMS si tu banco ofrece token."
            ),
            narrationScript = "El fraude bancario en Android suele usar troyanos que colocan una pantalla falsa encima de la app de tu banco para capturar tu clave y código SMS. En pocos minutos pueden vaciar tus ahorros o hacer transferencias sin permiso. Para evitarlo, nunca instales archivos APK recibidos por mensaje, niega los permisos de Accesibilidad y superposición a apps ajenas y usa el token oficial de tu banco."
        ),
        ThreatGuideItem(
            id = "mineria",
            videoResId = R.raw.threat_mineria,
            title = "Minería de Monedas",
            subtitle = "Uso oculto de tu celular para generar criptomonedas",
            severity = ThreatSeverity.MEDIA,
            accentColor = Color(0xFFEAB308),
            whatIs = "Ocurre cuando una app o página usa la fuerza de tu teléfono en secreto para resolver cálculos y ganar dinero digital.",
            simpleExample = "Dejas un juego pirata o una página abierta y, aunque no hagas nada, el celular se calienta y la batería cae rápido.",
            whyItMatters = "Exprime tu procesador sin permiso, arruina tu batería antes de tiempo y vuelve lento todo el equipo.",
            risks = listOf(
                "Sobrecalentamiento constante que daña la batería y chips.",
                "Teléfono lento, trabado y batería que dura muy poco.",
                "Consumo extra de datos móviles si ocurre en segundo plano."
            ),
            howToProtect = listOf(
                "Revisa en Ajustes > Batería qué apps gastan energía sin usarlas.",
                "Desinstala juegos modificados o apps fuera de Google Play.",
                "Usa un navegador con bloqueo de scripts y cierra pestañas raras."
            ),
            narrationScript = "La minería oculta de criptomonedas ocurre cuando una app o sitio web usa tu procesador en secreto para ganar dinero para otra persona. Esto provoca sobrecalentamiento, lentitud y acorta la vida útil de tu batería. Para protegerte, revisa en Ajustes de Batería qué apps consumen energía en segundo plano, borra juegos modificados y usa un navegador con bloqueo de scripts."
        ),
        ThreatGuideItem(
            id = "apps_ocultas",
            videoResId = R.raw.threat_apps_ocultas,
            title = "Apps Ocultas",
            subtitle = "Programas invisibles que actúan sin que los notes",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFA855F7),
            whatIs = "Son aplicaciones instaladas en tu teléfono que esconden su ícono o usan un nombre en blanco para pasar desapercibidas.",
            simpleExample = "Instalas una app de linterna; desaparece de tu menú, pero sigue activa sin que la veas gastando batería y mostrando anuncios.",
            whyItMatters = "Una app legítima no necesita esconderse; si se oculta, suele espiar o saturar tu celular.",
            risks = listOf(
                "Muestran publicidad invasiva aunque no estés usando ninguna app.",
                "Espían tu ubicación, mensajes o lo que haces sin que lo notes.",
                "Consumen batería y datos móviles sin que sepas qué los gasta."
            ),
            howToProtect = listOf(
                "Revisa la lista completa en Ajustes > Aplicaciones y busca nombres raros.",
                "Desinstala apps desconocidas o sin ícono visible desde Ajustes.",
                "Activa Google Play Protect para detectar programas ocultos."
            ),
            narrationScript = "Las apps ocultas esconden su ícono o dejan su nombre en blanco para que no las notes en tu menú. Una aplicación confiable nunca necesita esconderse: si se oculta, suele mostrar anuncios invasivos, gastar tus datos o espiarte. Entra a Ajustes, abre Aplicaciones, busca espacios en blanco o íconos raros y desinstala cualquier app que no reconozcas."
        ),
        ThreatGuideItem(
            id = "apps_inseguras",
            videoResId = R.raw.threat_apps_inseguras,
            title = "Apps Inseguras",
            subtitle = "Aplicaciones que piden demasiado o llevan años abandonadas",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFF97316),
            whatIs = "Son apps que piden permisos innecesarios, envían datos sin protección o no reciben actualizaciones de seguridad.",
            simpleExample = "Una app de notas que te pide acceso a tus contactos y micrófono, o un juego antiguo que nadie actualiza desde hace años.",
            whyItMatters = "Cada permiso de más y cada fallo sin corregir abre una puerta para que abusen de tu información.",
            risks = listOf(
                "Recopilan y venden tus datos personales sin que lo necesiten.",
                "Envían información sin candado que cualquiera en Wi-Fi puede leer.",
                "Tienen fallos viejos que atacantes aprovechan para entrar."
            ),
            howToProtect = listOf(
                "Quita permisos que no tengan sentido en Ajustes > Privacidad.",
                "Desinstala apps que no reciban actualizaciones hace mucho tiempo.",
                "Elige alternativas conocidas y bien valoradas en Play Store o F-Droid."
            ),
            narrationScript = "Las apps inseguras piden permisos que no necesitan, envían tus datos sin cifrar o llevan años sin recibir actualizaciones. Cada permiso innecesario o fallo sin reparar expone tu información personal. Revisa en Ajustes los permisos de cada app, quita los que no tengan sentido y borra aplicaciones abandonadas hace años."
        ),
        ThreatGuideItem(
            id = "copias_no_oficiales",
            videoResId = R.raw.threat_copias_no_oficiales,
            title = "Copias No Oficiales",
            subtitle = "Versiones modificadas de apps famosas con riesgos ocultos",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Son copias alteradas de aplicaciones reales descargadas fuera de la tienda oficial para prometer funciones extra o gratis.",
            simpleExample = "Bajar un instalador de WhatsApp Plus o un juego modificado con monedas infinitas desde una página web o enlace de redes.",
            whyItMatters = "Quien modificó esa copia pudo meter código oculto para robar tus chats, cuentas o dinero.",
            risks = listOf(
                "Pueden robar tus conversaciones, fotos y contraseñas bancarias.",
                "Suspenden o bloquean tu cuenta oficial por usar versiones alteradas.",
                "Instalan virus o anuncios ocultos difíciles de eliminar después."
            ),
            howToProtect = listOf(
                "Descarga apps solo desde Google Play Store o fuentes oficiales.",
                "Desactiva el permiso de instalar apps desconocidas en Ajustes.",
                "Borra cualquier app modificada y cambia tus contraseñas."
            ),
            narrationScript = "Las copias no oficiales son versiones alteradas de aplicaciones famosas, como WhatsApp Plus o juegos modificados descargados fuera de la tienda oficial. Nadie garantiza qué código oculto agregó quien modificó el archivo: pueden robar tus chats, meter virus o hacer que suspendan tu cuenta. Descarga solo de fuentes oficiales y desactiva la instalación de orígenes desconocidos."
        )
    )

    private val englishThreats: List<ThreatGuideItem> = listOf(
        ThreatGuideItem(
            id = "phishing",
            videoResId = R.raw.threat_phishing,
            title = "Phishing",
            subtitle = "Scam messages or emails designed to steal your data",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFF97316),
            whatIs = "A scam where someone pretends to be your bank or a trusted company to trick you into entering passwords or personal data on fake websites.",
            simpleExample = "You get a text saying your package has an unpaid fee and asking you to tap a link to pay by card on a cloned website.",
            whyItMatters = "With a single click, scammers can drain your bank accounts, hijack your WhatsApp, or steal your identity to commit fraud.",
            risks = listOf(
                "Stolen banking passwords and unauthorized access to your money.",
                "Hijacked social media, email, and WhatsApp accounts.",
                "Unrecognized charges or identity theft used to scam others."
            ),
            howToProtect = listOf(
                "Never tap links in urgent texts or emails; open the official app directly.",
                "Always check the full web address before typing any password.",
                "Turn on two-factor authentication for your bank, email, and social accounts."
            ),
            narrationScript = "Phishing is a digital scam where fraudsters pretend to be your bank or a delivery company to steal your data. For example, you receive an urgent message about a held package with a link to a fake website. If you fall for it, within minutes they can break into your bank account, make unauthorized charges, or hijack your WhatsApp and email. To protect yourself on Android, be skeptical of urgent messages, always open the official app directly, and enable two-factor authentication."
        ),
        ThreatGuideItem(
            id = "sim_swapping",
            videoResId = R.raw.threat_sim_swapping,
            title = "SIM Swapping",
            subtitle = "Hijacking your phone number using a cloned SIM card",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFA855F7),
            whatIs = "An attack where a criminal convinces your mobile carrier to transfer your phone number to their SIM card, taking over your calls and text messages.",
            simpleExample = "Your phone suddenly loses all signal and shows 'No service' while a thief receives your banking verification codes on another phone.",
            whyItMatters = "Whoever controls your phone number receives your SMS security codes and can reset passwords for your bank and apps.",
            risks = listOf(
                "Access to your mobile banking using SMS recovery codes.",
                "Password resets across your email, WhatsApp, and social media.",
                "Complete loss of cellular signal and control over your phone line."
            ),
            howToProtect = listOf(
                "Switch from SMS codes to an authenticator app for two-factor security.",
                "Set a security PIN or passcode directly with your mobile carrier.",
                "Enable SIM card lock with a PIN inside Android Settings."
            ),
            narrationScript = "SIM swapping happens when a criminal tricks your mobile carrier into transferring your phone number to their own SIM card. Suddenly your phone loses signal completely and your messages start going to them. With your line in their hands, they can receive SMS codes, reset your passwords, and empty your accounts. Protect yourself by switching from SMS to an authenticator app, adding a carrier lock PIN, and turning on your SIM card PIN in Android Settings."
        ),
        ThreatGuideItem(
            id = "malware",
            videoResId = R.raw.threat_malware,
            title = "Malware",
            subtitle = "Harmful software hidden inside fake apps",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Any app or program designed to spy on you, show aggressive ads, damage your phone, or steal information without your permission.",
            simpleExample = "You download a free app outside the official store to watch live sports, and it secretly starts reading your messages and recording your screen.",
            whyItMatters = "This hidden software can spy on everything you type, steal your banking credentials, and control your phone remotely.",
            risks = listOf(
                "Spying on passwords, private messages, and banking information.",
                "Severe battery drain, mobile data usage, and extreme slowdowns.",
                "Silent installation of extra viruses or paid subscriptions without consent."
            ),
            howToProtect = listOf(
                "Install apps only from Google Play Store or verified trusted stores.",
                "Turn off the permission to install unknown apps in Settings.",
                "Keep Google Play Protect active and update Android regularly."
            ),
            narrationScript = "Malware is malicious software designed to sneak onto your phone and operate behind your back. It often comes disguised as a free app downloaded outside the official store. Once installed, it can spy on everything you type, steal banking passwords, and take control of your device. On Android, only download apps from verified stores, disable unknown app installs, and keep Google Play Protect turned on."
        ),
        ThreatGuideItem(
            id = "ransomware",
            videoResId = R.raw.threat_ransomware,
            title = "Ransomware",
            subtitle = "Locking your files hostage in exchange for a ransom",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFF43F5E),
            whatIs = "A type of virus that locks your phone or encrypts your photos with a secret key so you cannot open them, demanding money to give them back.",
            simpleExample = "You open a suspicious attachment and a red screen locks your photos and documents, demanding a payment to unlock your device.",
            whyItMatters = "You can permanently lose family memories and important documents, and paying the ransom never guarantees you will get them back.",
            risks = listOf(
                "Complete lock of your screen or photos using a secret encryption key.",
                "Permanent loss of photos, contacts, and work documents.",
                "Financial extortion and possible leak of your private information."
            ),
            howToProtect = listOf(
                "Keep regular backups of your photos and files in a separate location.",
                "Never open APK files or attachments sent by unknown contacts.",
                "Keep Android and all your apps up to date with security patches."
            ),
            narrationScript = "Ransomware is an attack that holds your photos, documents, or entire phone screen hostage, demanding money to restore access. You can lose precious memories and work files in seconds, and paying the ransom never guarantees recovery. Your best defense on Android is backing up regularly, never installing APK files from strangers, and keeping your system updated."
        ),
        ThreatGuideItem(
            id = "apnd",
            videoResId = R.raw.threat_apnd,
            title = "Unwanted Apps (PUAs)",
            subtitle = "Extra apps that slow you down and collect your data",
            severity = ThreatSeverity.MEDIA,
            accentColor = Color(0xFFEAB308),
            whatIs = "Apps you never asked for or that come preinstalled, quietly collecting data, showing ads, or draining battery without offering real value.",
            simpleExample = "You buy a new phone and find preinstalled games or cleaners that send alerts every hour and refuse to be deleted.",
            whyItMatters = "Filling your device with these apps drains battery, eats storage, and exposes your usage habits.",
            risks = listOf(
                "Hidden battery drain, mobile data usage, and wasted storage.",
                "Excessive collection of your preferences and installed apps.",
                "Overall slowdowns and annoying pop-ups on your screen."
            ),
            howToProtect = listOf(
                "Uninstall or disable preinstalled apps you do not use in Settings.",
                "Check the permissions of free flashlight or cleaner apps.",
                "Download only from Google Play and read reviews before installing."
            ),
            narrationScript = "Potentially unwanted apps, or PUAs, are programs that arrive uninvited or come preinstalled without providing real value. Even when they look harmless, they drain battery and mobile data in the background while tracking your habits. To stay protected, open Settings and uninstall or disable apps you do not use, avoid miracle cleaner apps, and always check reviews before installing."
        ),
        ThreatGuideItem(
            id = "adware",
            videoResId = R.raw.threat_adware,
            title = "Adware (Invasive Ads)",
            subtitle = "Out-of-place ads that take over your screen",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFF97316),
            whatIs = "Software that triggers full-screen ads outside the app and opens web pages on its own.",
            simpleExample = "You install a free photo editor, and days later casino ads pop up whenever you unlock your phone or open WhatsApp.",
            whyItMatters = "Many aggressive ads redirect you to fake sites built to steal your information or install viruses.",
            risks = listOf(
                "Automatic redirects to scam pages or unwanted subscriptions.",
                "Constant ads that block normal use of your phone.",
                "Tracking of your browsing to build a commercial profile."
            ),
            howToProtect = listOf(
                "Find the most recently installed app and uninstall it right away.",
                "Revoke the 'Display over other apps' permission in Settings.",
                "Enable Google Play Protect and block pop-ups in your browser."
            ),
            narrationScript = "Adware is invasive advertising that pops up full screen even when you are not using the culprit app. It is more than just annoying: many of those ads redirect you to scam sites or fake subscriptions. If this happens, uninstall the last app you downloaded, revoke the display over other apps permission in Settings, and keep Google Play Protect active."
        ),
        ThreatGuideItem(
            id = "monitorizacion",
            videoResId = R.raw.threat_monitorizacion,
            title = "Monitoring & Spyware",
            subtitle = "Hidden apps that track your location and microphone",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Hidden spyware apps that record your microphone, read your messages, and send your location to someone else without warning.",
            simpleExample = "Someone grabs your phone without permission and installs an app disguised as a calculator that reports where you are in real time.",
            whyItMatters = "They completely violate your privacy and put your physical safety, accounts, and private conversations at risk.",
            risks = listOf(
                "Exact tracking of your location and daily routes.",
                "Hidden microphone eavesdropping and camera access.",
                "Reading of private messages, calls, and passwords."
            ),
            howToProtect = listOf(
                "Watch for the green or orange camera and microphone indicator dots.",
                "Check in Settings which apps have location and accessibility permissions.",
                "Use a strong alphanumeric password and never share it."
            ),
            narrationScript = "Covert monitoring, or spyware, consists of hidden programs that watch your location, microphone, and messages without notifying you. This threat destroys your privacy and can put your personal safety at risk. Regularly check Settings to see which apps have location or accessibility access, watch for the green camera or microphone indicator dot, and protect your phone with a password only you know."
        ),
        ThreatGuideItem(
            id = "ofuscacion",
            videoResId = R.raw.threat_ofuscacion,
            title = "Obfuscation",
            subtitle = "Disguised code and links hiding malicious intent",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFA855F7),
            whatIs = "Disguising an app's code or links so neither you nor an antivirus can easily tell what it is really doing.",
            simpleExample = "You download a free flashlight, but its hidden code reads your messages using scrambled names that confuse security checks.",
            whyItMatters = "It allows harmful apps to slip past security filters and operate silently inside your phone.",
            risks = listOf(
                "Antivirus tools may fail to spot the danger when scanning the app.",
                "You grant risky permissions believing they are harmless.",
                "Shortened links lead you directly to fake or dangerous sites."
            ),
            howToProtect = listOf(
                "Install apps only from Google Play or verified trusted stores.",
                "Review actual permissions in Settings > Apps.",
                "Keep Play Protect enabled and avoid strange shortened links."
            ),
            narrationScript = "Obfuscation means disguising an app's code or links to hide its true intent and evade security filters. That way a seemingly harmless app can read your messages or open fake websites without raising suspicion. To protect yourself on Android, install only from official stores, review each app's real permissions in Settings, and stay away from shortened links from strangers."
        ),
        ThreatGuideItem(
            id = "fraude_bancario",
            videoResId = R.raw.threat_fraude_bancario,
            title = "Banking Fraud",
            subtitle = "Fake overlays that steal banking passwords and codes",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "An attack where malicious apps place fake screens on top of your banking app to steal your login, password, and one-time codes.",
            simpleExample = "You open your bank app and an identical pop-up asks for your PIN and SMS code; typing them sends them straight to a thief.",
            whyItMatters = "With your credentials and verification codes, attackers can empty your bank account in just minutes.",
            risks = listOf(
                "Direct theft of money through unauthorized transfers.",
                "Capture of passwords, PINs, and one-time verification codes.",
                "Lockout or loss of control over your mobile banking."
            ),
            howToProtect = listOf(
                "Deny Accessibility and overlay permissions to untrusted apps.",
                "Never install APK files sent via text message or email.",
                "Use biometrics and replace SMS codes with your bank's in-app token."
            ),
            narrationScript = "Banking fraud on Android often uses trojans that place a fake screen on top of your bank app to steal your password and SMS code. Within minutes they can drain your savings or make unauthorized transfers. To prevent this, never install APK files sent by message, deny Accessibility and overlay permissions to unknown apps, and use your bank's official token."
        ),
        ThreatGuideItem(
            id = "mineria",
            videoResId = R.raw.threat_mineria,
            title = "Crypto Mining",
            subtitle = "Secretly using your phone to generate cryptocurrency",
            severity = ThreatSeverity.MEDIA,
            accentColor = Color(0xFFEAB308),
            whatIs = "When an app or webpage secretly uses your phone's processing power to solve calculations and earn digital money for someone else.",
            simpleExample = "You leave a pirated game or webpage open and, even while idle, your phone gets hot and the battery drops rapidly.",
            whyItMatters = "It pushes your processor without permission, wears out your battery prematurely, and slows down your entire device.",
            risks = listOf(
                "Constant overheating that damages the battery and internal chips.",
                "Sluggish, freezing phone with very short battery life.",
                "Extra mobile data consumption while running in the background."
            ),
            howToProtect = listOf(
                "Check Settings > Battery to see which apps drain power while unused.",
                "Uninstall modified games or apps downloaded outside Google Play.",
                "Use a browser with script blocking and close suspicious tabs."
            ),
            narrationScript = "Hidden cryptocurrency mining happens when an app or website secretly uses your processor to make money for someone else. This causes overheating, slow performance, and shortens your battery's lifespan. To stay safe, check Battery settings for apps draining power in the background, delete modified games, and use a browser that blocks scripts."
        ),
        ThreatGuideItem(
            id = "apps_ocultas",
            videoResId = R.raw.threat_apps_ocultas,
            title = "Hidden Apps",
            subtitle = "Invisible programs acting without you noticing",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFA855F7),
            whatIs = "Apps installed on your phone that hide their icon or use a blank name so they go unnoticed.",
            simpleExample = "You install a flashlight app; it disappears from your app drawer, yet keeps running unseen while draining battery and showing ads.",
            whyItMatters = "A legitimate app has no reason to hide; when one hides itself, it is usually spying or flooding your phone with ads.",
            risks = listOf(
                "Showing invasive ads even when you are not using any app.",
                "Spying on your location, messages, or activity unnoticed.",
                "Draining battery and mobile data without you knowing the cause."
            ),
            howToProtect = listOf(
                "Check the full list in Settings > Apps and look for blank or odd names.",
                "Uninstall unknown apps or iconless entries right from Settings.",
                "Enable Google Play Protect to detect hidden programs."
            ),
            narrationScript = "Hidden apps conceal their icon or leave their name blank so you do not spot them in your app drawer. A trustworthy app never needs to hide: if it hides, it is usually showing invasive ads, eating your data, or spying on you. Open Settings, go to Apps, look for blank spaces or strange icons, and uninstall anything you do not recognize."
        ),
        ThreatGuideItem(
            id = "apps_inseguras",
            videoResId = R.raw.threat_apps_inseguras,
            title = "Insecure Apps",
            subtitle = "Apps that ask for too much or are years out of date",
            severity = ThreatSeverity.ALTA,
            accentColor = Color(0xFFF97316),
            whatIs = "Apps that request unnecessary permissions, transmit data without encryption, or no longer receive security updates.",
            simpleExample = "A simple notes app asking for your contacts and microphone, or an old game that has not been updated in years.",
            whyItMatters = "Every extra permission and unpatched flaw opens a door for someone to abuse your personal information.",
            risks = listOf(
                "Collecting and selling personal data they do not need.",
                "Sending unencrypted data that anyone on public Wi-Fi can read.",
                "Containing old vulnerabilities attackers can easily exploit."
            ),
            howToProtect = listOf(
                "Revoke permissions that make no sense in Settings > Privacy.",
                "Uninstall apps that have not been updated in a long time.",
                "Choose well-known, well-reviewed alternatives on Play Store or F-Droid."
            ),
            narrationScript = "Insecure apps ask for permissions they do not need, send your data unencrypted, or go years without updates. Every unnecessary permission or unpatched bug exposes your personal information. Review each app's permissions in Settings, revoke anything that makes no sense, and remove abandoned apps."
        ),
        ThreatGuideItem(
            id = "copias_no_oficiales",
            videoResId = R.raw.threat_copias_no_oficiales,
            title = "Unofficial Copies",
            subtitle = "Modified versions of popular apps with hidden risks",
            severity = ThreatSeverity.CRITICA,
            accentColor = Color(0xFFEF4444),
            whatIs = "Altered copies of real apps downloaded outside the official store that promise extra or free features.",
            simpleExample = "Downloading a WhatsApp Plus installer or a modded game with unlimited coins from a random website or social media link.",
            whyItMatters = "Whoever modified that copy could have slipped in hidden code to steal your chats, accounts, or money.",
            risks = listOf(
                "They can steal your conversations, photos, and banking passwords.",
                "Your official account may be suspended or permanently banned.",
                "They install viruses or hidden ads that are hard to remove later."
            ),
            howToProtect = listOf(
                "Download apps only from Google Play Store or official sources.",
                "Disable the permission to install unknown apps in Settings.",
                "Delete any modified app and change your passwords right away."
            ),
            narrationScript = "Unofficial copies are altered versions of popular apps, like WhatsApp Plus or modded games downloaded outside the official store. No one can guarantee what hidden code the modifier added: they can steal your chats, sneak in viruses, or get your account banned. Only download from official sources and turn off unknown app installs."
        )
    )

    fun threatsFor(lang: AppLanguage): List<ThreatGuideItem> = when (lang) {
        AppLanguage.SPANISH -> threats
        AppLanguage.ENGLISH -> englishThreats
    }
}
