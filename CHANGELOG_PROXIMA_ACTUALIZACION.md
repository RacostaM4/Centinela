# Centinela — Cambios acumulados para la próxima actualización (post `v0.3.1-beta`)

> Estado actual: **en preparación** (aún NO se ha generado ni subido un nuevo `.aab` a Play Console).
> Repositorio: `https://github.com/RacostaM4/Centinela`
> Carpeta de respaldo Drive: `G:\Mi unidad\Centinela - Play Store Open Beta (v0.3.0-beta)`

---

## ✨ Nuevas funciones

1. **Soporte bilingüe completo: Español / Inglés (`ES` / `EN`)**
   - Nuevo selector de idioma **instantáneo** en **Configuración → Idioma** (sin reiniciar la app).
   - Selector rápido **`ES | EN`** también disponible en la pantalla de bienvenida (**Onboarding**).
   - Persistencia local en `AppPreferences` (`centinela_prefs`), respetada incluso al restablecer valores predeterminados.
   - Traducción completa de navegación, paneles, los **19 auditores de seguridad**, explicaciones educativas, escalas de seguridad, **5 rangos**, recompensas del Arsenal, generador de contraseñas, limpiador EXIF, fondos/tarjetas compartibles, protocolos de emergencia y las **13 guías de Sabiduría** (con aviso claro en inglés indicando que la locución de los videos está en español).
   - Nuevo archivo `app/src/main/res/values-en/strings.xml`.

2. **Narración neuronal natural en español en las 13 videoguías offline de Sabiduría** (`9a5d4b8`)
   - Se eliminó la voz robótica del motor `TextToSpeech` de Android.
   - Los 13 videos (`threat_*.mp4`, ~57–63 s cada uno, `18.54 MB` total) incluyen locución neuronal en español de México (`es-MX-JorgeNeural` vía `edge-tts`) sincronizada diapositiva por diapositiva, con pronunciación cuidada de anglicismos (`Phishing`, `SIM Swapping`, `Malware`, `Ransomware`, `Adware`, `NIP`, `APK`, `APND`) y volumen normalizado (`-19.4` a `-19.9 dB`).
   - Nuevo control nativo **Silenciar / Activar audio** en el reproductor.

3. **Nueva transición animada oficial de marca Noctua** (`090a348`)
   - Integración de `noctua-core:core-design` (`NoctuaBrandSplash(CENTINELA)`) con la animación oficial de Búho → Faro Esmeralda al abrir la app.

---

## 🛠️ Correcciones y mejoras técnicas

4. **Corrección crítica de reproducción de videos offline en Sabiduría** (`d2d837f`)
   - **Causa 1 corregida:** Los 13 MP4 originales tenían alto impar (`720×405`), rechazado por decodificadores H.264 por hardware en Android (ej. Vivo V2441). Re-codificados a **`768×432`** (múltiplo de 16, exacto 16:9), H.264 Constrained Baseline (`level 3.1`, `yuv420p`, `+faststart`) y AAC `44.1 kHz` estéreo.
   - **Causa 2 corregida:** Reemplazo de `VideoView` (`SurfaceView`) por **`TextureView` + `MediaPlayer`** dentro de `ModalBottomSheet` en Compose, eliminando pantallas negras y fallos de composición.
   - Carga offline blindada con `openRawResourceFd` + `androidResources { noCompress += listOf("mp4") }`.
   - Nuevo **`Slider` interactivo** para adelantar/retroceder, toque en el video para pausar/reproducir, indicador de carga, pantalla de error con botón **Reintentar** y pausa automática al salir de la app (`ON_PAUSE`/`ON_STOP`).

5. **Pruebas y garantías de privacidad**
   - **`0` permisos `android.permission.INTERNET`** verificados en el manifiesto combinado (100% On-Device).
   - Nuevas pruebas unitarias de regresión:
     - Validación automática de los 13 MP4 (`ftyp`/`moov`/`avcC`/`mp4a` y dimensiones pares).
     - Validación automática de traducciones completas y distintas en inglés para rangos, recompensas, temas y las 13 guías de amenazas.

---

## 📋 Notas de la versión listas para Google Play Console

```xml
<es-419>
• Nuevo idioma inglés: cambia entre Español e Inglés al instante desde Configuración o al iniciar la app (incluye los 19 auditores, rangos, herramientas y las 13 guías).
• Videoguías offline renovadas: corregimos la reproducción en dispositivos Android y añadimos narración neuronal natural en español en las 13 guías de Sabiduría, con barra de progreso y control de silencio.
• Nueva animación oficial Noctua Faro Esmeralda al abrir la app.
• Mismo compromiso: 100% offline y sin permiso de Internet.
</es-419>
<en-US>
• Full English support: switch between Spanish and English instantly from Settings or Onboarding (all 19 auditors, ranks, Arsenal tools, and 13 threat guides).
• Upgraded offline video guides: fixed playback compatibility across Android devices and added natural Spanish neural voice narration to all 13 Wisdom guides, with seek bar and mute controls.
• New official Noctua Emerald Lighthouse launch animation.
• Same privacy promise: 100% offline with zero Internet permission.
</en-US>
```
