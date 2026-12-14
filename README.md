# Unreel

**Usa Instagram y YouTube sin Reels ni Shorts.** App para Android, libre (GPL-3.0) y gratuita, sin anuncios,
sin cuentas y sin enviar datos a ningún sitio.

Unreel no reemplaza Instagram ni YouTube: funciona **dentro de las apps oficiales**. Cuando abres el visor de
Reels o de Shorts, Unreel te saca de ahí. Todo lo demás (mensajes, historias, publicar, buscar, notificaciones)
sigue funcionando igual.

> Proyecto independiente, inspirado en las funciones de SocialLite. No tiene relación con SocialLite, Meta ni Google
> ni usa código de ninguno de ellos.

## Estado

🚧 **v0.1 en desarrollo.** Primera versión: bloqueo de Reels (Instagram) y Shorts (YouTube).

## Cómo funciona

Unreel usa el **servicio de accesibilidad** de Android, que permite a una app leer qué hay en pantalla y pulsar
botones por el usuario. Lo usamos solo para esto:

1. Android avisa a Unreel cuando cambia la pantalla de **Instagram o YouTube**. De otras apps no recibe nada
   (ver `app/src/main/res/xml/unreel_accessibility_service.xml`).
2. Si la pantalla actual es el visor de Reels o Shorts (lo reconoce por los identificadores internos de esas
   vistas), Unreel pulsa **atrás**.
3. Nada se guarda ni se envía. Los únicos ajustes se guardan en el propio móvil.

Código principal: `app/src/main/java/com/unreel/app/service/UnreelAccessibilityService.kt`.
Reglas de bloqueo: `app/src/main/java/com/unreel/app/rules/BlockRule.kt`.

## Instalar la versión de desarrollo (sin ordenador)

Cada cambio en `main` se compila solo en GitHub. Desde el móvil Android:

1. Abre la página de la [release `dev`](../../releases/tag/dev) y descarga `unreel-dev.apk`.
2. Ábrelo y acepta instalar apps de origen desconocido para tu navegador si te lo pide.
3. Abre Unreel y activa el servicio (ver el paso 4 de la sección siguiente).

Las siguientes versiones se instalan por encima, sin desinstalar.

## Compilar con Android Studio

Requisitos: [Android Studio](https://developer.android.com/studio) (gratis, Windows/macOS/Linux) y un móvil Android 8.0
o superior con cable USB. No hace falta emulador.

1. En Android Studio: **File → Open** y elige esta carpeta. Espera a que termine "Gradle sync" (la primera vez
   descarga varios GB).
2. En el móvil, activa las **Opciones de desarrollador** (Ajustes → Información del teléfono → pulsa 7 veces
   "Número de compilación") y dentro activa **Depuración USB**.
3. Conecta el móvil, acepta el aviso de depuración y pulsa ▶ **Run** en Android Studio.
4. En el móvil, abre Unreel → "Abrir ajustes de accesibilidad" → Unreel → activar.
   - En Android 13 o superior la opción puede salir **en gris** ("ajuste restringido") porque la app no viene de
     Google Play. Solución: Ajustes → Aplicaciones → Unreel → menú ⋮ → **Permitir ajustes restringidos**, y vuelve
     a activarlo.

## Si un bloqueo deja de funcionar: modo diagnóstico

Instagram y YouTube cambian sus identificadores internos con algunas actualizaciones. Para encontrar los nuevos:

1. En Unreel, activa **Modo diagnóstico**.
2. Abre un Reel o un Short y vuelve a Unreel. Verás la lista de identificadores de esa pantalla (también salen en
   Logcat con el filtro `tag:UnreelDiag` si usas Android Studio), por ejemplo
   `com.instagram.android:id/clips_viewer_view_pager (androidx.viewpager.widget.ViewPager)`.
4. Busca el que corresponda al visor a pantalla completa, añádelo a `viewIds` en `BlockRule.kt` y abre un *pull
   request*.

## Hoja de ruta

Resumen: bloqueo de Reels y Shorts → Explorar y vídeos recibidos por mensaje → temporizador, Post Mode y Sleep Mode →
ocultar feed, modo solo mensajes y Hard Mode → estadísticas → **navegador filtrado** como SocialLite → más redes.

Detalle completo, con criterios de "listo" y la comparación con SocialLite: [ROADMAP.md](ROADMAP.md).

## Contribuir

Cualquier ayuda es bienvenida, sobre todo identificadores actualizados para las reglas. Abre un *issue* o un *pull
request*.

## Licencia

[GPL-3.0-or-later](https://www.gnu.org/licenses/gpl-3.0.html). Puedes usar, estudiar, modificar y compartir Unreel.
Si distribuyes una versión modificada, también tiene que ser libre bajo la misma licencia.
