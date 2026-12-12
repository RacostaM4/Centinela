![Centinela — La sabiduría es tu mejor defensa](docs/assets/centinela-banner.jpg)

# Centinela — By Noctua Security
**"La sabiduría es tu mejor defensa"**

[![Sitio Oficial](https://img.shields.io/badge/Sitio_Web-GitHub_Pages-38BDF8?style=for-the-badge)](https://racostam4.github.io/Centinela/)
[![Versión](https://img.shields.io/badge/Versi%C3%B3n-0.3.0--beta-10B981?style=for-the-badge)](https://github.com/RacostaM4/Centinela/releases/latest)
[![Privacidad](https://img.shields.io/badge/Privacidad-100%25_On--Device-0EA5E9?style=for-the-badge)](https://racostam4.github.io/Centinela/privacy.html)
[![Licencia](https://img.shields.io/badge/Licencia-MIT-64748B?style=for-the-badge)](LICENSE)

**Centinela** es la aplicación móvil nativa para Android (Kotlin + Jetpack Compose + Material 3) insignia de **Noctua Security**. Audita la configuración real de tu dispositivo mediante APIs nativas del sistema operativo, evalúa tu privacidad con puntuación ponderada y educa contra amenazas reales mediante **13 videoguías integradas 100% offline**.

---

## Privacidad 100% On-Device (Verificable)

- **Cero permiso `INTERNET`** en `AndroidManifest.xml`: la app es técnicamente incapaz de enviar datos a servidores externos.
- **Cero telemetría, cero cuentas, cero analítica y cero anuncios.**
- **100% local:** auditorías, cálculo de rangos, generador de contraseñas, limpiador EXIF, exportación de tarjetas/wallpapers y los 13 videos MP4 viven y se ejecutan dentro de tu teléfono.
- Cumplimiento transparente bajo la **LFPDPPP (México)** en [Aviso de Privacidad](https://racostam4.github.io/Centinela/privacy.html).

---

## Motor de Auditoría Real: 19 Controles en 5 Áreas

Centinela no usa listas manuales: consulta directamente el SDK de Android (`KeyguardManager`, `StorageManager`, `Settings.*`, `ConnectivityManager`, `PackageManager`, `AutofillManager`, `NfcAdapter`) con filtros rápidos (**Todos · Pendientes · Protegidos**) y puntuación ponderada por impacto real de riesgo:

| Área de Seguridad | Controles Nativos | Puntuación Escalonada / Detalle |
|---|---|---|
| **1. Dispositivo Físico y Pantalla** | 4 controles | Bloqueo de pantalla (escala de seguridad y privacidad legal), cifrado interno (FBE), privacidad de notificaciones en bloqueo y bloqueo automático (≤ 60 s). |
| **2. Cuentas, Claves y Respaldo** | 3 controles | **Gestor de contraseñas:** KeePassDX (+9), Bitwarden (+8), Proton Pass (+7). **2FA sin SMS:** Aegis (+9), Ente Auth (+8), 2FAS (+7). **Almacenamiento cifrado:** Cryptomator/Syncthing (+5), Proton Drive (+4), Nextcloud (+3). |
| **3. Red y Conexiones** | 4 controles | **Navegador privado:** Firefox/Mull (+5), Brave (+3), DuckDuckGo (+3). DNS Privado (DoT), **VPN auditada:** Mullvad (+6), Proton VPN (+5), IVPN (+5) y exposición Bluetooth/NFC. |
| **4. Aplicaciones y Permisos** | 4 controles | **Teclado offline:** HeliBoard (+5), FUTO (+5), AnySoftKeyboard (+3). Permisos anómalos por categoría de app, orígenes desconocidos (APKs) y vigilancia de Accesibilidad anti-spyware. |
| **5. Integridad del Sistema y Hábito** | 4 controles | Integridad del SO (root / `su` / `test-keys`), antigüedad de parches de seguridad, Depuración USB (ADB) y constancia local de auditorías. |

---

## Sabiduría Digital: 13 Videoguías MP4 100% Offline

Cada amenaza incluye su **propio logo vectorial**, un **video MP4 integrado en la app** (`0:26`, H.264/AAC con ejemplos cotidianos, riesgos y pasos concretos en Android) y botón opcional de **narración por voz en español** (Android `TextToSpeech` offline):

| Vista previa del reproductor integrado | |
|---|---|
| ![Intro Phishing](docs/assets/video-phishing-intro.png) | ![¿Qué es SIM Swapping](docs/assets/video-sim-que-es.png) |
| ![Riesgos Fraude Bancario](docs/assets/video-fraude-riesgos.png) | ![Protección Ransomware](docs/assets/video-ransomware-proteccion.png) |

| Logo | Amenaza | Riesgo | Enfoque del video |
|:---:|---|:---:|---|
| <img src="docs/assets/logo-threat-phishing.png" width="38" /> | **Phishing** | Alto | Mensajes urgentes y páginas clonadas para robar claves. |
| <img src="docs/assets/logo-threat-sim_swapping.png" width="38" /> | **SIM Swapping** | Crítico | Secuestro de tu número celular para interceptar códigos SMS. |
| <img src="docs/assets/logo-threat-malware.png" width="38" /> | **Malware** | Crítico | Programas dañinos ocultos en apps falsas fuera de tiendas oficiales. |
| <img src="docs/assets/logo-threat-ransomware.png" width="38" /> | **Ransomware** | Crítico | Secuestro de fotos y pantalla a cambio de un rescate. |
| <img src="docs/assets/logo-threat-apnd.png" width="38" /> | **Apps No Deseadas (APND)** | Medio | Bloatware y PUA que ralentizan el equipo y recopilan hábitos. |
| <img src="docs/assets/logo-threat-adware.png" width="38" /> | **Adware** | Alto | Publicidad invasiva fuera de contexto y redirecciones a estafas. |
| <img src="docs/assets/logo-threat-monitorizacion.png" width="38" /> | **Monitorización / Spyware** | Crítico | Espionaje silencioso de micrófono, cámara, ubicación y mensajes. |
| <img src="docs/assets/logo-threat-ofuscacion.png" width="38" /> | **Ofuscación** | Alto | Código y enlaces disfrazados para evadir antivirus y engañar al usuario. |
| <img src="docs/assets/logo-threat-fraude_bancario.png" width="38" /> | **Fraude Bancario** | Crítico | Troyanos con pantallas superpuestas falsas que roban NIP y códigos. |
| <img src="docs/assets/logo-threat-mineria.png" width="38" /> | **Minería de Monedas** | Medio | Cryptojacking oculto que sobrecalienta el procesador y agota la batería. |
| <img src="docs/assets/logo-threat-apps_ocultas.png" width="38" /> | **Apps Ocultas** | Crítico | Aplicaciones invisibles sin ícono o con nombre en blanco. |
| <img src="docs/assets/logo-threat-apps_inseguras.png" width="38" /> | **Apps Inseguras** | Alto | Apps con permisos abusivos, sin cifrado o abandonadas sin parches. |
| <img src="docs/assets/logo-threat-copias_no_oficiales.png" width="38" /> | **Copias No Oficiales** | Crítico | APKs modificados (como WhatsApp Plus) con código oculto. |

Además, *Sabiduría Digital* incluye **Protocolos de Emergencia** (Regla 3-2-1, Viajes/Redes Públicas, Primeros 15 min ante robo), **Alternativas Privadas Verificadas**, **Mitos vs. Realidad** y **Glosario Esencial**.

---

## Sistema de 5 Rangos, Emblemas y Recompensas Offline

| <img src="docs/assets/rank-1-polluelo.png" width="56" /> | <img src="docs/assets/rank-2-aprendiz.png" width="56" /> | <img src="docs/assets/rank-3-vigilante.png" width="56" /> | <img src="docs/assets/rank-4-centinela.png" width="56" /> | <img src="docs/assets/rank-5-gran-buho.png" width="56" /> |
|:---:|:---:|:---:|:---:|:---:|
| **1. Polluelo** | **2. Aprendiz** | **3. Vigilante** | **4. Centinela** | **5. Gran Búho** |
| ≥ 25% · 1 pluma | ≥ 45% · 2 plumas | ≥ 65% · 3 plumas | ≥ 82% · 4 plumas | ≥ 98% · Top 1% |

- **7 temas visuales con contraste WCAG AA:** Sistema, Oscuro, Claro y temas Pro desbloqueables (*AMOLED*, *Terminal*, *Noctua Gold* y *Platino*).
- **Arsenal offline desbloqueable:** Generador de contraseñas criptográficas, Limpiador EXIF local, Modo Discreto (cambio de ícono del launcher), Tarjetas de Rango descargables (`1080×1350`), Fondos AMOLED con borde azul neón, Protocolo ante robo y Contingencia Familiar.

---

## Requisitos de Desarrollo Local

- **Android Studio** reciente
- **JDK 21** (Temurin / OpenJDK 21)
- **Android SDK:** `minSdk = 26` (Android 8.0), `targetSdk = 34` (Android 14), Jetpack Compose BOM `2024.06.00`
- Pruebas incluidas: `AuditReportAndRankTest`, `ThreatGuideCatalogTest` y `AuditEngineInstrumentedTest`

---

## Visión Noctua Security

A mediano plazo, Centinela ampliará su evaluación escalonada a correo cifrado, calendario y buscador privado, además de distribuirse oficialmente en **F-Droid** y **Google Play**. A largo plazo, **Noctua Security** construirá un ecosistema propio de herramientas *privacy-first* y educación abierta en ciberseguridad.

---

## Licencia y Autor

- **Licencia:** [MIT](LICENSE)
- **Autor:** René Omar Acosta — **Noctua Security** (Allende, Coahuila, México)
- **Sitio Web Oficial:** https://racostam4.github.io/Centinela/
