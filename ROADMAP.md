# Hoja de ruta de Unreel

Objetivo: tener en Android, gratis y con código libre, las funciones de SocialLite, y mejorarlas usando las apps
nativas en lugar de la web.

Cada versión tiene una lista de tareas y un **"Listo cuando"**: lo que hay que comprobar en un móvil real para darla por
terminada. Las versiones están ordenadas por prioridad, pero se puede cambiar el orden.

Leyenda: `[ ]` pendiente · `[~]` en curso · `[x]` hecho

---

## Fase 0 — Infraestructura

Antes de añadir funciones: que el proyecto compile, se pueda probar cómodamente y esté publicado.

- [~] Esqueleto del proyecto (Gradle, manifest, servicio de accesibilidad, pantalla de ajustes)
- [ ] Primera compilación correcta
- [x] Añadir `LICENSE` con el texto oficial de la GPL-3.0
- [ ] Crear el repositorio público `Unreel` en GitHub y subir el código
- [~] GitHub Actions: compilar el APK en cada *push* y publicarlo en una *release* de desarrollo descargable desde
      el móvil
- [~] Clave de firma fija para las versiones de desarrollo, guardada como secreto de GitHub, para poder actualizar
      la app sin desinstalarla
- [~] Modo diagnóstico visible **dentro de la app** (lista de identificadores con botón de copiar), además de Logcat
- [ ] Icono de la app

**Listo cuando:** desde el móvil Android se descarga el APK de GitHub, se instala por encima de la versión anterior y
el diagnóstico se ve sin ordenador.

## v0.1 — Bloqueo básico

- [~] Bloquear el visor de Reels en Instagram (vuelve atrás)
- [~] Bloquear el reproductor de Shorts en YouTube (vuelve atrás)
- [ ] Verificar y corregir los identificadores de vista con el modo diagnóstico (ahora tienen `TODO`)
- [ ] Probar que **no** hay falsos positivos: portada de YouTube con la fila de Shorts, feed de Instagram con vídeos
      normales, historias, mensajes, perfil

**Listo cuando:** abrir Reels o Shorts desde la pestaña, un enlace o la portada te saca siempre, y el resto de las
apps se usa con normalidad durante un día.

## v0.2 — Instagram más limpio

- [ ] Bloquear **Explorar** (la cuadrícula de la pestaña Buscar), manteniendo la barra de búsqueda
- [ ] **Reel recibido por mensaje:** dejar ver ese Reel, pero bloquear al deslizar al siguiente. Idea: recordar que
      la pantalla anterior era un chat y bloquear solo cuando cambia el vídeo.
- [ ] Lo mismo para un Short recibido en YouTube
- [ ] Mensaje propio de Unreel al bloquear (pantalla breve en lugar del aviso flotante)

**Listo cuando:** se puede buscar a una persona sin ver Explorar, y ver un Reel enviado por un amigo sin poder seguir
deslizando.

## v0.3 — Tiempo y pausas

- [ ] **Temporizador de sesión:** contador visible mientras usas Instagram o YouTube (capa flotante del servicio de
      accesibilidad, `TYPE_ACCESSIBILITY_OVERLAY`)
- [ ] **Límite diario** por app, con aviso al llegar
- [ ] **Post Mode:** pausar todos los bloqueos 10 minutos para publicar, con cuenta atrás en una notificación
- [ ] **Sleep Mode:** bloqueo total de las apps elegidas entre dos horas (p. ej. 23:30–7:00)

**Listo cuando:** se puede publicar un Reel propio con el Post Mode y, a la hora fijada, Instagram queda bloqueado
hasta la mañana.

## v0.4 — Controles avanzados

- [ ] **Ocultar el feed o los sugeridos** tapándolos con una capa encima (no se puede modificar otra app, pero sí
      dibujar por encima)
- [ ] **Modo solo mensajes:** al abrir Instagram, ir directo a los mensajes y bloquear el resto
- [ ] **Hard Mode:** que desactivar Unreel o sus bloqueos cueste esfuerzo (esperar, escribir una frase…)
- [ ] Escala de grises opcional mientras usas esas apps

**Listo cuando:** con el modo solo mensajes activo se puede chatear con normalidad pero no se ve ninguna otra
pantalla.

## v0.5 — Estadísticas locales

- [ ] Tiempo por app y por día, Reels/Shorts bloqueados, tendencia semanal
- [ ] Todo guardado solo en el móvil (Room o DataStore), con opción de borrarlo

**Listo cuando:** la pantalla de estadísticas muestra datos reales de una semana de uso.

## v0.6 — Navegador filtrado (como SocialLite)

Para quien prefiera no tener las apps nativas, o para redes cuya app no se pueda controlar bien.

- [ ] Pestañas de Instagram y YouTube en un `WebView` dentro de Unreel
- [ ] Reglas de CSS/JS para ocultar Reels, Shorts, Explorar, sugeridos y anuncios, y redirecciones de URL
      (`/reels/` → inicio, `/shorts/` → reproductor normal)
- [ ] Sesiones separadas por cuenta
- [ ] Opción "Abrir en Unreel" al detectar que se abre la app nativa

**Listo cuando:** se puede usar Instagram entero en Unreel (feed, mensajes, perfil) sin ver ningún Reel.

## Más adelante

- [ ] Más redes: TikTok (bloqueo total), Facebook, Snapchat (Spotlight), X y Reddit
- [ ] **Reglas actualizables** sin publicar versión nueva (descarga desde GitHub; requiere permiso `INTERNET`, decisión
      pendiente)
- [ ] Traducciones (inglés primero)
- [ ] Publicar en **F-Droid**
- [ ] Extensión de navegador para ordenador con las mismas reglas
- [ ] Control parental (gestionar los bloqueos de otro móvil)

## Funciones de SocialLite y dónde quedan

| SocialLite | Unreel |
|---|---|
| Sin Reels ni Shorts | v0.1 |
| Sin Explorar | v0.2 |
| Ver un vídeo enviado, sin seguir deslizando | v0.2 |
| Temporizador, límites | v0.3 |
| Post Mode (10 min) | v0.3 |
| Sleep Mode | v0.3 |
| Ocultar feed, sugeridos, historias o comentarios | v0.4 |
| Modo solo DMs | v0.4 |
| Hard Mode | v0.4 |
| Escala de grises | v0.4 |
| Estadísticas de uso | v0.5 |
| Navegador con la web filtrada | v0.6 |
| Varias cuentas de Instagram | Ya lo hace la app nativa (en el navegador filtrado, v0.6) |
| Audio en segundo plano y PiP en YouTube | No previsto (función de YouTube Premium) |
| Notificaciones de Instagram y Snapchat | Ya las da la app nativa |
| Filtrado de posts con IA | No previsto por ahora |
| Más redes | Más adelante |
| Control parental | Más adelante |
