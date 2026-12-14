# Unreel: investigación y plan

_Clon libre (GPL-3.0) de SocialLite. Última actualización: 14/12/2026_

## 0. Plan elegido: app de Android (14/12/2026)

Decisión: Unreel será una **app de Android en Kotlin** que bloquea Reels y Shorts **dentro de las apps nativas**
mediante el servicio de accesibilidad. Se desarrolla en Windows con Android Studio y se prueba en un móvil Android
real. No hace falta Mac ni cuenta de pago.

- **Ventaja frente a SocialLite:** al usar la app nativa se mantienen las funciones que la web no tiene (subir vídeos a
  historias, música, notificaciones) y no hay lentitud ni cierres de sesión.
- **Navegador filtrado (como SocialLite): pendiente.** Se hará más adelante (ver la hoja de ruta en el README).
- **Scrolless** (GPL-3.0, compatible con nuestra licencia) se usa solo como referencia. Bloquea los visores de vídeos
  cortos y tiene temporizadores, pero no el resto de funciones de SocialLite. Si se reutiliza algún fragmento suyo,
  hay que citarlo.
- **Distribución:** APK en GitHub Releases y, más adelante, F-Droid. Google Play es opcional (25 $ una vez) y revisa
  con lupa las apps que usan accesibilidad.
- **Aviso para usuarios:** en Android 13+ las apps instaladas fuera de Google Play necesitan "Permitir ajustes
  restringidos" para poder activar la accesibilidad.

## 0b. Descartado: iPhone sin Mac

Una app nativa de iOS necesita macOS y Xcode. El bloqueo con Tiempo de Uso (Family Controls) solo está disponible con
la cuenta de pago de Apple Developer: las cuentas gratuitas ("Personal Team") no tienen esa capacidad. Por eso la v1 de
Unreel **no es una app**, sino tres piezas que funcionan en el iPhone sin compilar nada:

| Función de SocialLite | Cómo la hace Unreel v1 |
|---|---|
| Instagram/YouTube sin Reels, Shorts, Explorar ni sugeridos | **Userscript** (JS + CSS) que se ejecuta en Safari mediante la app gratuita y de código abierto *Userscripts* (quoid/userscripts) |
| Bloquear la app nativa y redirigir | **Automatización de Atajos**: "Al abrir Instagram → abrir https://www.instagram.com en Safari" (o directamente desinstalar la app nativa) |
| Post Mode (10 min para publicar) | El atajo pregunta "¿Publicar o navegar?" y guarda la hora en un archivo; si han pasado menos de 10 minutos, no redirige (pendiente de probar) |
| Límites de tiempo y Sleep Mode | Tiempo de Uso nativo de iOS (Límites de apps, Tiempo de inactividad) + guía en el README |
| Audio en segundo plano / PiP de YouTube | Safari ya admite PiP en vídeos web |
| Reglas actualizables | El userscript se actualiza desde GitHub (`@updateURL` / `@downloadURL`) |

**Flujo de desarrollo en Windows:**
1. Escribir `unreel.user.js` en VS Code.
2. Probar en Chrome/Firefox con Violentmonkey o Tampermonkey y la vista móvil de las herramientas de desarrollo
   (F12 → icono de móvil), con instagram.com y youtube.com.
3. Pasarlo al iPhone: iCloud Drive para Windows sincroniza la carpeta que usa la app Userscripts, o se instala desde
   la URL raw de GitHub.

**Ventaja extra:** el mismo script funciona en navegadores de escritorio y en Android (Firefox + Violentmonkey), así que
Unreel es multiplataforma desde el primer día.

**Qué no podemos hacer así:** pantalla de bloqueo propia sobre la app nativa, Live Activity, widgets ni una interfaz de
app propia. Las secciones 3 y 4 describen la futura app nativa, por si algún día hay Mac y cuenta de desarrollador.

## 1. Enfoque: clon en "sala limpia"

No usamos código, recursos, textos ni diseño de SocialLite. Reproducimos **funcionalidades** a partir de lo que es público
(App Store, web, FAQ, reseñas) y de nuestra propia inspección de instagram.com y youtube.com.

- La app de iOS que se descarga de la App Store está cifrada con el DRM de Apple (FairPlay). Para leer su binario habría
  que descifrarla con un iPhone con jailbreak, y saltarse esa protección es ilegal en la UE (Directiva 2001/29/CE,
  art. 6) aunque el fin sea estudiarla.
- Aunque se pudiera leer, copiar su código en un proyecto GPL-3.0 sería una infracción de copyright y podría tumbar el
  repositorio entero.
- La parte que de verdad tiene valor (qué ocultar y qué redirigir en cada web) la podemos escribir nosotros
  inspeccionando las webs en el navegador del ordenador con el modo móvil.

## 2. Qué hace SocialLite (deducido de fuentes públicas)

### Arquitectura en iPhone

| Pieza | Cómo lo hace (deducido) | Tecnología de Apple |
|---|---|---|
| Ver Instagram/YouTube "limpios" | Carga la **web** de cada red dentro de la app y oculta partes con CSS/JS. Un análisis notó que iOS ofrecía las contraseñas guardadas de la web en el login, señal de que es un web view. | `WKWebView`, `WKUserScript`, `WKContentRuleList` |
| Bloquear las apps nativas | Al abrir la app real aparece una pantalla propia con un botón "Abrir en SocialLite". | Screen Time: `FamilyControls`, `ManagedSettings`, extensiones `ShieldConfiguration` y `ShieldAction` |
| Elegir apps a bloquear | El usuario las vuelve a elegir en el selector de Apple, porque iOS no deja a las apps ver qué hay instalado. | `FamilyActivityPicker` |
| Sleep Mode, rutinas, Post Mode (10 min) | Bloqueos programados y desbloqueos temporales. | `DeviceActivity` (extensión `DeviceActivityMonitor`) |
| Temporizador en la Dynamic Island | Cuenta atrás del Post Mode. | `ActivityKit` (Live Activities) |
| Idioma forzado a inglés | La 1.2.1 arregló el bloqueo en móviles con otro idioma forzando el inglés: sus filtros dependían de textos de la interfaz. | Cabecera `Accept-Language` / parámetro `hl=en` |
| Varias cuentas de Instagram | Hasta 10 cuentas. | Un `WKWebsiteDataStore(forIdentifier:)` por cuenta (iOS 17+) |
| YouTube en segundo plano y PiP | Opción de seguir con el audio, PiP o parar al salir. | `AVAudioSession` (.playback), PiP de `WKWebView` |
| Notificaciones IG/Snapchat (beta) | Piden **iniciar sesión otra vez** para activarlas. Seguramente un servidor suyo consulta tu cuenta. | Push (APNs) + servidor |
| Hard Mode | Para desactivarlo hay que pasar retos: escribir un texto sin fallos, dibujar, multiplicar y esperar 60 s. | Lógica propia |

### Qué se ve dentro de la app

**Instagram:** barra inferior con Inicio, Buscar, Mensajes y Perfil, sin Reels. Buscar no tiene cuadrícula de Explorar.
Los vídeos normales del feed se reproducen. Un Reel recibido por DM se puede ver, pero al deslizar al siguiente sale uno
en blanco y vuelve al chat. Fallo conocido: los Reels publicados en perfiles grandes se ven como posts normales.

**YouTube:** barra inferior con Inicio y Tú, sin Shorts. La portada está vacía hasta que buscas. Búsqueda y canales
funcionan.

### Ajustes

- Fijos (no se pueden desactivar): bloquear Reels y bloquear Shorts.
- Gratis: ocultar anuncios y sugeridos, escala de grises, recordatorios de scroll, temporizador de sesión, sin autoplay,
  modo solo búsqueda, ocultar recomendados y comentarios en YouTube, quitar contenido para adultos.
- De pago (Pro): ocultar comentarios, historias o el feed entero, modo solo DMs, cambiar de cuenta, modo oscuro,
  bloqueador de anuncios de YouTube, descanso programado, widgets y favoritos.
- Precio: 9,99 $/mes o 29,99 $/año según su web; en la App Store aparecen más planes, incluidos familiares.

### Puntos débiles según las reseñas (nuestras oportunidades)

- Lentitud, cierres de sesión y funciones rotas, porque Instagram funciona como web.
- No se pueden subir vídeos a posts o historias, ni usar Mejores Amigos, editar fotos o poner música.
- Algunos usuarios dejaron de recibir notificaciones de DMs al bloquear la app nativa.
- Privacidad: la etiqueta de la App Store incluye identificadores usados para rastrear, y su política dice que recoge qué
  plataformas abres. Nosotros: cero analítica y cero servidores.

## 3. Futuro: arquitectura de una app nativa (requiere Mac + cuenta de pago)

```
App (SwiftUI)
├── Pestañas: Instagram | YouTube | Ajustes
├── WebContainer (WKWebView, un almacén de datos por cuenta)
│   ├── Motor de reglas: carga rules/*.json
│   │   ├── CSS que oculta elementos   → WKUserScript (al empezar a cargar el documento)
│   │   ├── JS: MutationObserver + vigilancia de pushState para cambios de URL sin recarga
│   │   ├── Redirecciones de URL       → WKNavigationDelegate (/reels/ → /, /shorts/ → /watch)
│   │   └── Bloqueo de peticiones (anuncios) → WKContentRuleList
│   └── Idioma forzado a inglés para que los selectores sean estables
├── Extensiones de Screen Time
│   ├── ShieldConfiguration: pantalla propia sobre la app nativa
│   ├── ShieldAction: botón "Abrir en <nuestra app>"
│   └── DeviceActivityMonitor: horarios, Sleep Mode, Post Mode
└── (más adelante) Live Activity, widgets
rules/                         ← repositorio de reglas versionado; la app lo descarga de GitHub
├── instagram.json
└── youtube.json
```

**Por qué las reglas van separadas del código:** Instagram y YouTube cambian su HTML a menudo. Si las reglas se
descargan de GitHub, se arregla un filtro con un commit, sin esperar a que Apple revise una versión nueva, y cualquiera
puede proponer arreglos.

## 4. Requisitos y obstáculos

1. **Hace falta un Mac.** Xcode solo funciona en macOS, y las extensiones de Screen Time son obligatoriamente nativas
   (Swift). Desde Windows hay alternativas parciales: Macs en la nube, compilar con GitHub Actions (gratis en repos
   públicos) o React Native/Expo con compilación en la nube. Todas complican la depuración en el iPhone.
2. **Cuenta de Apple Developer (99 $/año).** Es necesaria para usar Screen Time y para publicar.
3. **Permiso de Family Controls (Distribution).** Apple lo tiene que aprobar a mano, para la app y para cada extensión.
   En los foros de Apple hay muchos desarrolladores que esperan semanas sin respuesta. Hay que pedirlo pronto.
4. **Limitación conocida:** según los foros de Apple, desde el botón de la pantalla de bloqueo no hay una forma oficial
   de abrir directamente tu propia app. Hay que investigar el método que se usa en la práctica (por ejemplo, una
   notificación local que el usuario toca).
5. **Revisión de la App Store.** Apple puede rechazar apps que solo envuelven webs de terceros. Hay que aportar valor
   propio (bloqueo, rutinas, estadísticas).
6. **Términos de uso de las redes.** Meta y Google pueden considerar que modificar su web va contra sus condiciones.
   El audio en segundo plano de YouTube es una función de YouTube Premium: es la parte con más riesgo.
7. **Distribución gratuita fuera de la App Store.** En la UE existen tiendas alternativas (por ejemplo, AltStore PAL),
   pero también requieren cuenta de desarrollador y la aprobación notarial de Apple.

## 5. Hoja de ruta propuesta

- **v0.1:** app con dos pestañas (Instagram y YouTube) en `WKWebView`, sin Reels, Shorts, Explorar ni portada de
  YouTube. Reglas incluidas en la app.
- **v0.2:** reglas descargables desde GitHub, ajustes (anuncios, sugeridos, comentarios, solo DMs), varias cuentas.
- **v0.3:** bloqueo de las apps nativas con Screen Time + pantalla de bloqueo propia.
- **v0.4:** Post Mode, Sleep Mode, temporizador y Live Activity.
- **Después:** Hard Mode, estadísticas locales, más redes.

## Fuentes

- Ficha de SocialLite en la App Store: https://apps.apple.com/app/id6757661674
- Web, precios y FAQ: https://sociallite.app/ · https://sociallite.app/pricing/ · https://sociallite.app/faq/
- Análisis detallado (HabitDoom): https://habitdoom.com/blog/sociallite-review
- Foros de Apple sobre Family Controls: https://developer.apple.com/forums/tags/family-controls
- Proyectos abiertos de referencia: Scrolless (https://github.com/DuarteBarbosaDev/Scrolless), AntiReels
  (https://github.com/mxmxmarexmxm/AntiReels)
