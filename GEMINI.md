# Reglas Permanentes del Proyecto — Centinela (Noctua Security)

Este archivo define las reglas obligatorias que todo agente, subagente o workflow debe respetar al trabajar en **Centinela** (*"La sabiduría es tu mejor defensa"*), aplicación insignia de **Noctua Security** (René Omar Acosta · Allende, Coahuila, México).

## 1. Privacidad 100% On-Device (Innegociable)
- **NUNCA** declarar `android.permission.INTERNET` en `AndroidManifest.xml` ni agregar SDKs de analítica, crashlytics, publicidad o telemetría.
- Toda auditoría, cálculo de rango, generador de contraseñas, limpiador EXIF y exportación de tarjetas/fondos se ejecuta **localmente en el dispositivo**.
- Cumplir con la **LFPDPPP** (México) en `docs/privacy.html` y nunca exponer correos personales ni archivos `.jks` o APKs firmados en el repositorio.

## 2. Estándares Técnicos Android (Kotlin + Jetpack Compose)
- **Compatibilidad obligatoria:** `minSdk = 26`, `targetSdk = 36`, Compose BOM `2024.06.00` (Compose UI 1.6.x).
  - En `androidx.compose.ui.graphics.Path`, usar `quadraticBezierTo` (NO `quadraticTo`, que es de Compose 1.7+).
  - En `android.graphics.Path`, usar `quadTo`.
- **Estabilidad y rendimiento:**
  - Mantener `@Immutable` en los modelos de dominio (`SecurityCheck`, `CheckEducation`, `RecommendedAppOption`, `AuditReport`).
  - Usar `InstalledAppScanner` para detectar paquetes instalados en nuevos auditores de apps.
  - Al cambiar íconos del launcher (`AppIconManager`), habilitar siempre el alias nuevo **antes** de deshabilitar los demás.
  - Envolver aperturas externas de URLs (`uriHandler.openUri`) en `runCatching`.
- **Puntuación ponderada y escalonada:**
  - Los controles de apps recomendadas deben ofrecer **al menos 3 alternativas verificadas** (Play Store o F-Droid) con puntuación diferenciada por privacidad (`earnedPoints` parcial vs. `pointsWeight`).
  - Las recompensas y temas Pro solo se desbloquean cuando el usuario conquista el umbral real del rango (`AuditEngine.requiredScoreForRank`).

## 3. Diseño Visual y Contraste (7 Temas)
- Estilo sobrio, moderno y profesional de ciberseguridad (inspirado en Proton / 1Password / Mullvad).
- Mantener contraste **WCAG AA (≥ 4.5:1)** en los 7 temas (`SYSTEM`, `DARK`, `LIGHT`, `AMOLED`, `TERMINAL`, `NOCTUA_GOLD`, `PLATINUM`).
- En tarjetas descargables y wallpapers (`WallpaperGenerator`), mantener el ícono oficial `R.drawable.ic_launcher_foreground` arriba a la izquierda, `"By Noctua Security"` abajo a la derecha y el azul cian de marca `#38BDF8`.

## 4. Sincronización y Flujo Óptimo
- Cuando cambie el número de auditores o categorías, actualizar siempre en el mismo bloque:
  1. `app/src/androidTest/java/com/noctuasilens/centinela/core/security/AuditEngineInstrumentedTest.kt`
  2. `app/src/test/java/com/noctuasilens/centinela/domain/model/AuditReportAndRankTest.kt`
  3. `docs/index.html` y `fastlane/metadata/android/es-ES/full_description.txt`
- Para auditorías grandes o tareas en varios módulos, delegar exploración en paralelo a agentes ligeros (`flash` / `research`) para mantener limpio el contexto principal.
