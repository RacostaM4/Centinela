# Guía de Publicación en Beta Abierta — Centinela (`com.noctuasilens.centinela`)

> [!IMPORTANT]
> Google Play exige que **la primera creación de la app y la primera subida del archivo `.aab`** se realicen manualmente desde [Google Play Console](https://play.google.com/console). A partir de esa primera subida, los lanzamientos a Beta Abierta pueden automatizarse por completo con el workflow incluido en `.github/workflows/play-open-beta.yml`.

---

## 1. Archivos generados para el lanzamiento
- **App Bundle firmado:** `app/build/outputs/bundle/release/app-release.aab`
- **Keystore de firma:** `release.keystore` *(¡guárdalo en un lugar seguro junto con `keystore.properties`! Si se pierde, Google Play no permitirá actualizar la app con el mismo `applicationId`)*
- **Configuración de firma:** `app/build.gradle.kts` (lee `keystore.properties` localmente o variables de entorno en CI/CD).

---

## 2. Crear la aplicación en Google Play Console
1. Entra a [Google Play Console](https://play.google.com/console) con tu cuenta de desarrollador.
2. Haz clic en **Crear aplicación**:
   - **Nombre de la aplicación:** `Centinela`
   - **Idioma predeterminado:** `Español (España) – es-ES` (o `Español (Latinoamérica)`)
   - **¿Es una aplicación o un juego?:** `Aplicación`
   - **¿Gratuita o de pago?:** `Gratuita`
3. Acepta las declaraciones de políticas para desarrolladores y haz clic en **Crear aplicación**.

---

## 3. Completar el Panel de configuración inicial (Políticas y Formularios)

En el menú izquierdo ve a **Panel de control** y completa cada sección obligatoria:

### A. Política de privacidad y correos oficiales (`noctuasecurity.org`)
- **GitHub Pages ya está activo** con la URL pública verificada:
  `https://racostam4.github.io/Centinela/privacy.html`
- Pega esa URL en el campo de Política de privacidad.
- **Correos oficiales ya publicados en `privacy.html` (usa los mismos en Play Console):**
  - **Correo de contacto de la ficha / soporte Centinela:** `soporte-centinela@noctuasecurity.org`
  - **Privacidad y Derechos ARCO:** `privacidad@noctuasecurity.org`
  - **Soporte general de la marca:** `soporte@noctuasecurity.org`

### B. Acceso a la aplicación
- Selecciona: **Todas las funciones están disponibles sin acceso especial** (la app no tiene cuentas, login ni muros de pago).

### C. Anuncios
- Selecciona: **No, mi aplicación no contiene anuncios**.

### D. Clasificación de contenido
- Inicia el cuestionario, ingresa tu correo de contacto y selecciona categoría **Utilidad, productividad, comunicación u otros**.
- Responde **No** a violencia, contenido sexual, lenguaje, sustancias, juegos de azar y funciones sociales/compartir ubicación.

### E. Público objetivo y contenido
- Selecciona **13 años o más** (o **18 años o más** / mayores de edad; evita marcar niños menores de 13 años para no activar requisitos extra de Familias).
- Responde **No** a "¿Tu ficha de Play Store podría atraer a niños de forma involuntaria?".

### F. Aplicaciones de noticias / COVID-19 / Finanzas / Gobierno
- Marca **No** según corresponda.

### G. Seguridad de datos (Data Safety)
- **¿Tu aplicación recopila o comparte alguno de los tipos de datos de usuario obligatorios?** → **No**.
- *(Centinela no declara `INTERNET` en `AndroidManifest.xml`, no tiene telemetría, ni cuentas, ni SDKs de terceros; todo ocurre 100% on-device).*

### H. Declaración de permisos sensibles (`QUERY_ALL_PACKAGES`)
Como [AndroidManifest.xml](app/src/main/AndroidManifest.xml) declara `android.permission.QUERY_ALL_PACKAGES`, Play Console te pedirá justificarlo en **Contenido de la aplicación > Permisos sensibles**:
- **Funcionalidad principal / Categoría:** Aplicación de **seguridad y auditoría local de privacidad** (antimalware/auditor de permisos y superficie de ataque on-device).
- **Explicación sugerida (copia y pega):**
  > Centinela es una aplicación de auditoría de seguridad y privacidad 100% local (on-device) sin permiso de INTERNET. Utiliza `QUERY_ALL_PACKAGES` exclusivamente de forma local en el dispositivo para: (1) auditar permisos anómalos o riesgosos en las aplicaciones instaladas, (2) detectar aplicaciones instaladas de orígenes desconocidos y servicios de accesibilidad potencialmente riesgosos (anti-spyware), y (3) verificar la presencia de herramientas de seguridad recomendadas (gestores de contraseñas y autenticadores 2FA). Ninguna lista de aplicaciones ni dato del usuario sale jamás del dispositivo.
- **Video corto requerido por Google:** Si Play Console solicita un video de demostración en YouTube (oculto/unlisted), graba 20–30 segundos de pantalla mostrando cómo Centinela ejecuta la auditoría de "Aplicaciones y Permisos" y muestra los resultados localmente.

---

## 4. Configurar la Ficha de Play Store (`Crecimiento > Presencia en Google Play > Ficha de Play Store`)

Usa los textos ya preparados en `fastlane/metadata/android/es-ES/`:
- **Nombre de la app:** `Centinela`
- **Descripción breve:**
  `Auditoría de seguridad y privacidad 100% local (on-device) para Android.`
- **Descripción completa:** Contenido de `fastlane/metadata/android/es-ES/full_description.txt`.
- **Recursos gráficos obligatorios que deberás subir desde tu equipo:**
  1. **Ícono de la aplicación:** `512 × 512 px` (PNG 32-bit, sin alfa o estándar Play Store).
  2. **Gráfico de funciones (Feature Graphic):** `1024 × 500 px` (PNG o JPEG; nota: `docs/assets/centinela-banner.jpg` mide `851 × 315 px`, por lo que conviene redimensionarlo/exportarlo a `1024 × 500 px`).
  3. **Capturas de pantalla de teléfono:** Mínimo **2 capturas** (relación 16:9 o 9:16, lado mínimo 320 px, máximo 3840 px) tomadas directamente desde la app en un emulador o teléfono.

---

## 5. Subir el `.aab` y lanzar la Beta Abierta (`Pruebas abiertas`)
1. En el menú izquierdo ve a **Pruebas > Pruebas abiertas**.
2. Selecciona **Países o regiones** → Agrega los países donde quieras habilitar la beta (por ejemplo, México o Todos los países).
3. Haz clic en **Crear nueva versión**:
   - Si aparece la opción de **Play App Signing**, haz clic en **Continuar / Usar firma de aplicaciones de Google Play** (recomendado).
   - Sube el archivo `app-release.aab`.
   - En **Notas de la versión** (`es-ES`), describe brevemente la beta `0.3.1-beta` (`versionCode 4`).
4. Haz clic en **Siguiente** → revisa que no haya errores bloqueantes → **Guardar y publicar / Enviar a revisión**.
5. Una vez aprobada por Google, Play Console te dará el **enlace público de prueba abierta** para compartir con tus testers.

---

## 6. Automatización futura (CI/CD con GitHub Actions)
Una vez publicada la primera versión manualmente:
1. En Google Cloud Console, crea una **Cuenta de servicio** con rol de API de Google Play y descárgate el archivo JSON (`play-service-account.json`).
2. En Google Play Console (**Usuarios y permisos**), invita el correo de esa Service Account con permiso **Administrar versiones de prueba (Open testing)** / **Release Manager**.
3. En tu repositorio de GitHub (`Settings > Secrets and variables > Actions`), agrega estos 5 secretos:
   - `PLAY_KEYSTORE_BASE64`: salida de `base64 -w 0 release.keystore`
   - `PLAY_KEYSTORE_PASSWORD`: contraseña de `keystore.properties`
   - `PLAY_KEY_ALIAS`: `centinela`
   - `PLAY_KEY_PASSWORD`: contraseña de `keystore.properties`
   - `PLAY_SERVICE_ACCOUNT_JSON`: contenido completo del JSON de Service Account
4. Ejecuta el workflow **Publish Centinela to Google Play Open Beta** desde la pestaña **Actions** de GitHub.
