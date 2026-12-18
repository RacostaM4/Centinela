# Formularios y Declaración de Permisos — Centinela (`com.noctuasilens.centinela`)

Este documento contiene las respuestas exactas y justificaciones técnicas para completar **todos los requisitos de Google Play Console** y evitar rechazos en la revisión de la Beta Abierta (`0.3.1-beta`, `versionCode 4`).

---

## 1. Declaración de Permisos Sensibles (`QUERY_ALL_PACKAGES`) — ¡CRÍTICO PARA APROBACIÓN!

En **Contenido de la aplicación > Permisos sensibles > Consultar todos los paquetes (`QUERY_ALL_PACKAGES`)**, Google revisa estrictamente que la app tenga una **funcionalidad principal (Core Functionality)** que justifique ver todas las apps instaladas y que no pueda resolverse con `<queries>` limitados.

### A. Categoría / Caso de uso permitido por Google Play
- Selecciona: **Antivirus / Seguridad del dispositivo y auditoría de privacidad** (Device security, anti-malware, and privacy auditing).

### B. Explicación clara para copiar y pegar (Español)
> **Justificación de `QUERY_ALL_PACKAGES`:**
> Centinela es una aplicación nativa de auditoría de seguridad y privacidad **100% local (on-device)** que **no declara el permiso `INTERNET` en su `AndroidManifest.xml`**.
>
> El permiso `QUERY_ALL_PACKAGES` es indispensable para la funcionalidad principal de la aplicación: auditar en tiempo real la superficie de ataque local del dispositivo del usuario. En concreto, Centinela lo utiliza exclusivamente de forma local para:
> 1. **Auditoría de permisos anómalos:** Analizar qué aplicaciones instaladas por el usuario solicitan permisos sensibles o inconsistentes con su categoría (por ejemplo, cámaras, micrófono, ubicación, SMS o lectura de contactos en apps que no deberían requerirlos).
> 2. **Detección de riesgos de instalación y spyware:** Identificar aplicaciones instaladas fuera de tiendas oficiales (orígenes desconocidos / APKs) y verificar qué aplicaciones tienen habilitados servicios de Accesibilidad (`AccessibilityService`) potencialmente riesgosos.
> 3. **Verificación de herramientas de defensa:** Detectar si el usuario cuenta con aplicaciones esenciales de higiene digital instaladas (gestores de contraseñas, autenticadores 2FA offline, teclados privados, navegadores privados o clientes VPN).
>
> **¿Por qué no basta con `<queries>` específicos?**
> Porque el usuario puede tener instalada cualquier aplicación arbitraria de terceros con permisos riesgosos o servicios de accesibilidad activos; es técnicamente imposible predecir de antemano los `packageName` de apps potencialmente maliciosas o desconocidas.
>
> **Privacidad garantizada:** Al no contar con permiso `INTERNET`, es técnicamente imposible que Centinela recopile, transmita o comparta la lista de aplicaciones instaladas fuera del dispositivo.

### C. Versión en Inglés (Recomendado incluirla debajo, ya que muchos revisores de Play Store evalúan en inglés)
> **Why Centinela requires `QUERY_ALL_PACKAGES`:**
> Centinela is a 100% offline, on-device Android security and privacy auditing application that **does not declare `android.permission.INTERNET`**.
>
> `QUERY_ALL_PACKAGES` is strictly required for Centinela's core security auditing functionality:
> 1. **Anomalous Permission Auditing:** Inspects installed user apps locally to flag dangerous or unexpected permission combinations relative to app categories.
> 2. **Unknown Sources & Anti-Spyware Checks:** Audits apps installed from unknown sources and detects active Accessibility services that could indicate spyware or monitoring risks.
> 3. **Security Tool Verification:** Checks whether the user has installed recommended privacy tools (password managers, offline 2FA authenticators, private keyboards, private browsers, or VPN clients).
>
> A static `<queries>` element cannot be used because Centinela must audit arbitrary, unknown third-party apps installed on the user's device. Because Centinela has zero network permissions (`INTERNET` is absent from `AndroidManifest.xml`), no app inventory or user data ever leaves the device.

### D. Guion para el video corto de demostración (si Play Console lo solicita)
1. Graba la pantalla del teléfono/emulador (20–30 segundos, formato vertical).
2. Muestra la pantalla principal de **Centinela** ejecutando la auditoría.
3. Entra a la sección **Aplicaciones y Permisos** y muestra cómo detecta permisos anómalos, orígenes desconocidos y servicios de accesibilidad.
4. Sube el video a YouTube como **Oculto (Unlisted)** y pega el enlace en el formulario.

---

## 2. Permiso `ACCESS_NETWORK_STATE` (No sensible, pero útil documentar)
- **Uso:** Lectura estrictamente local para comprobar si el usuario tiene configurado **DNS Privado (DoT)** o un **túnel VPN activo**.
- **Nota:** No otorga acceso a Internet ni permite enviar o recibir tráfico de red.

---

## 3. Seguridad de Datos (Data Safety)
En **Contenido de la aplicación > Seguridad de datos**:
1. **¿Tu aplicación recopila o comparte alguno de los tipos de datos de usuario obligatorios?** → **No**.
2. **¿Todos los datos de usuario recopilados por tu aplicación se cifran en tránsito?** → No aplica (no hay recopilación ni tránsito de datos; no existe permiso `INTERNET`).
3. **¿Ofreces una forma de que los usuarios soliciten que se eliminen sus datos?** → No aplica (todo se guarda únicamente en `SharedPreferences` locales con `android:allowBackup="false"`, y el usuario puede restablecerlo desde Ajustes o borrando los datos de la app).

---

## 4. Política de Privacidad y Correos Oficiales (`noctuasecurity.org`)
- **URL en vivo (verificada HTTP 200):**
  `https://racostam4.github.io/Centinela/privacy.html`
- **Correos oficiales publicados en `docs/privacy.html`:**
  - **Soporte técnico / ficha de Play Store:** `soporte-centinela@noctuasecurity.org`
  - **Privacidad y Derechos ARCO:** `privacidad@noctuasecurity.org`
  - **Soporte general Noctua Security:** `soporte@noctuasecurity.org`
- El archivo `docs/privacy.html` ya detalla explícitamente el cumplimiento con la LFPDPPP (México), la ausencia de permiso `INTERNET`, el uso local de `QUERY_ALL_PACKAGES` y `ACCESS_NETWORK_STATE`, y los correos oficiales anteriores.

---

## 5. Otros formularios obligatorios del Panel de Control

| Sección en Play Console | Qué responder |
| :--- | :--- |
| **Acceso a la aplicación** | **Todas las funciones están disponibles sin acceso especial** (no requiere login, cuenta ni suscripción). |
| **Anuncios** | **No, mi aplicación no contiene anuncios**. |
| **Clasificación de contenido (IARC)** | Categoría: **Utilidad, productividad, comunicación u otros**. Responder **No** a violencia, contenido sexual, lenguaje, drogas, apuestas y funciones sociales. Resultado esperado: **Para todo público / 3+**. |
| **Público objetivo** | **13 años o más** (o **18 años o más**). Marcar **No** en "¿Tu ficha de Play Store podría atraer a niños de forma involuntaria?". |
| **Apps de noticias** | **No**. |
| **Apps financieras / Salud / Gobierno** | **No** (no ofrece servicios financieros, médicos ni gubernamentales). |

---

## 6. Ficha de Play Store (`es-ES`)
- **Nombre:** `Centinela`
- **Descripción breve:** `Auditoría de seguridad y privacidad 100% local (on-device) para Android.`
- **Descripción completa:** Copiar de `fastlane/metadata/android/es-ES/full_description.txt`.
- **Gráficos ya generados en `fastlane/metadata/android/es-ES/images/`:**
  - `icon.png` (`512 × 512 px`)
  - `featureGraphic.png` (`1024 × 500 px`)
- **Capturas de pantalla:** Toma al menos **2 capturas** de la app corriendo en tu teléfono o emulador (Dashboard de auditorías, Sabiduría Digital, Rangos/Arsenal).
