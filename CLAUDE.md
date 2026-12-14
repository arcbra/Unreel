# CLAUDE.md — Unreel

Contexto para Claude Code. Léelo antes de tocar nada.

## Qué es

Unreel es una app de **Android** libre (GPL-3.0-or-later) y gratuita que bloquea los Reels de Instagram y los Shorts de
YouTube **dentro de las apps oficiales**, usando el servicio de accesibilidad de Android. Es un clon funcional de la app
comercial SocialLite, hecho "en sala limpia".

- Autor: Marc. Habla español: **responde, comenta el código y escribe los textos de la interfaz en español**.
- Marc **está aprendiendo Kotlin con este proyecto**. Explica el porqué de los cambios, no solo el qué, y prefiere
  código simple y legible a abstracciones ingeniosas.
- Trabaja en Windows. Su móvil diario es un iPhone; para probar usa un **móvil Android real** (no emulador).

## Reglas del proyecto (no negociables)

1. **Sala limpia:** no uses código, recursos, textos ni diseño de SocialLite. Las funciones se deducen de fuentes
   públicas (ver `docs/investigacion.md`). No descompiles su APK ni su IPA.
2. **Privacidad:** nada de analítica, rastreo, anuncios, cuentas ni peticiones de red. Ningún permiso `INTERNET`
   salvo que Marc lo decida explícitamente (por ejemplo, para descargar reglas en el futuro).
3. **Licencia GPL-3.0:** cada archivo de código empieza con `// SPDX-License-Identifier: GPL-3.0-or-later`. Se puede
   reutilizar código de proyectos con licencia compatible (p. ej. Scrolless, GPL-3.0) **citando la fuente** en el
   archivo y en el README.
4. **Mínimo alcance del servicio de accesibilidad:** solo escucha los paquetes listados en
   `res/xml/unreel_accessibility_service.xml`. No guardes ni registres contenido de la pantalla (texto, mensajes);
   el modo diagnóstico solo vuelca **identificadores de vistas**.

## Arquitectura

```
app/src/main/
├── AndroidManifest.xml                       Actividad principal + declaración del servicio
├── res/xml/unreel_accessibility_service.xml  Qué eventos y qué apps escucha el servicio
├── res/values/strings.xml                    Nombre y descripción que ve el usuario en Accesibilidad
└── java/com/unreel/app/
    ├── service/UnreelAccessibilityService.kt El núcleo: detecta y pulsa "atrás"
    ├── rules/BlockRule.kt                    Lista de reglas (paquete + identificadores de vista)
    ├── data/UnreelPrefs.kt                   Ajustes en SharedPreferences
    ├── data/DiagnosticLog.kt                 Registro del modo diagnóstico (en memoria)
    └── ui/MainActivity.kt                    Pantalla única en Jetpack Compose (estado, interruptores)
```

**Cómo bloquea:** en cada evento de Instagram/YouTube, el servicio busca en la pantalla las vistas de `BlockRule.viewIds`.
Si alguna es visible y ocupa ≥ 60 % del alto de pantalla (para no confundir el visor con una fila pequeña de Shorts en
la portada), llama a `performGlobalAction(GLOBAL_ACTION_BACK)`. Hay una espera de 1,5 s entre bloqueos y los eventos
de cambio de contenido se revisan como mucho cada 300 ms.

**Modo diagnóstico:** con el interruptor activado, al cambiar de pantalla se guardan los identificadores de vista en
`DiagnosticLog` (se ven en la pantalla de Unreel) y en Logcat (tag `UnreelDiag`). También se registra cada bloqueo. Así se descubren los identificadores nuevos cuando Instagram o YouTube se actualizan.

## Estado actual (14/12/2026)

- v0.1 escrita **pero nunca compilada ni probada**. Lo primero es conseguir que compile y probarla en el móvil.
- Los identificadores de `BlockRule.kt` salen de otros proyectos y **no están verificados** con las versiones
  actuales de Instagram y YouTube (marcados con `TODO`).
- `LICENSE` (GPL-3.0) ya está en el repo. No hay `gradlew`/`gradle-wrapper.jar`.
  Android Studio no los necesita para abrir el proyecto; si hace falta el wrapper, genéralo con `gradle wrapper`.
- **Forma de probar elegida: GitHub Actions** (`.github/workflows/build.yml`). Cada *push* a `main` compila el APK y lo
  publica en la release `dev`; Marc lo descarga e instala desde el móvil. Su PC anda justo de espacio en disco, así
  que no cuentes con Android Studio ni emulador.
- Firma: los APK de Actions se firman con una clave fija (secretos `UNREEL_KEYSTORE_BASE64`, `UNREEL_KEYSTORE_PASSWORD`,
  `UNREEL_KEY_ALIAS`, `UNREEL_KEY_PASSWORD`). La clave y las contraseñas están en `secrets/` (ignorada por git):
  **nunca la subas ni muestres su contenido**.
- El modo diagnóstico también se muestra **dentro de la app** (`data/DiagnosticLog.kt`, con botón "Copiar todo"):
  Marc copia el registro y lo pega en el chat para ajustar las reglas.
- Repositorio: `arcbra/Unreel` en GitHub (público).

## Compilar

- Stack: Gradle 8.11.1, AGP 8.7.3, Kotlin 2.1.0, Compose BOM 2024.12.01, JDK 17, `compileSdk`/`targetSdk` 35,
  `minSdk` 26. Versiones en `gradle/libs.versions.toml`; se pueden actualizar.
- **Normal:** subir a `main` → pestaña Actions → APK en la release `dev`.
- Android Studio: File → Open → esta carpeta → Run con el móvil conectado por USB (depuración USB activada).
- Línea de comandos: `gradle assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
- En Android 13+, para activar la accesibilidad en una app instalada fuera de Play: Ajustes → Aplicaciones → Unreel →
  ⋮ → "Permitir ajustes restringidos".

## Hoja de ruta

En `ROADMAP.md`: fases con tareas, criterio de "listo cuando" y tabla de funciones de SocialLite. Al terminar una
tarea, márcala allí (`[x]`) en el mismo commit. Empieza por la Fase 0 (que compile, GitHub, diagnóstico en la app).

## Contexto y decisiones

- `docs/investigacion.md`: cómo funciona SocialLite, por qué se descartó iPhone (sin Mac ni cuenta de pago no hay
  Screen Time/Family Controls) y por qué se eligió Android.
- `applicationId` = `com.unreel.app`. Cambiarlo después de publicar una versión rompe las actualizaciones; si se
  cambia, que sea antes de la primera versión pública.
- Distribución prevista: APK en GitHub Releases y después F-Droid. Google Play es opcional.
