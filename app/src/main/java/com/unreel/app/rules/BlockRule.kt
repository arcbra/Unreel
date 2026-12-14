// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.rules

/**
 * Una regla de bloqueo: "si en [packageName] aparece alguna de estas vistas ocupando casi toda
 * la pantalla, sal de ahí".
 *
 * Los [viewIds] son los identificadores internos que Instagram y YouTube ponen a sus pantallas.
 * Pueden cambiar cuando esas apps se actualizan: si una regla deja de funcionar, activa el
 * modo diagnóstico en Unreel y mira en Logcat (filtro "UnreelDiag") los identificadores nuevos.
 */
data class BlockRule(
    val id: String,
    val appName: String,
    val title: String,
    val description: String,
    val packageName: String,
    val viewIds: List<String>,
)

object Rules {
    const val INSTAGRAM = "com.instagram.android"
    const val YOUTUBE = "com.google.android.youtube"

    val all: List<BlockRule> = listOf(
        BlockRule(
            id = "instagram_reels",
            appName = "Instagram",
            title = "Bloquear Reels",
            description = "Si se abre el visor de Reels, vuelve atrás.",
            packageName = INSTAGRAM,
            // TODO: confirmar con el modo diagnóstico en la versión actual de Instagram.
            viewIds = listOf(
                "$INSTAGRAM:id/clips_viewer_view_pager",
                "$INSTAGRAM:id/clips_viewer_container",
            ),
        ),
        BlockRule(
            id = "youtube_shorts",
            appName = "YouTube",
            title = "Bloquear Shorts",
            description = "Si se abre el reproductor de Shorts, vuelve atrás.",
            packageName = YOUTUBE,
            // TODO: confirmar con el modo diagnóstico en la versión actual de YouTube.
            viewIds = listOf(
                "$YOUTUBE:id/reel_recycler",
                "$YOUTUBE:id/reel_player_page_container",
                "$YOUTUBE:id/reel_watch_player",
            ),
        ),
    )

    fun forPackage(packageName: String): List<BlockRule> =
        all.filter { it.packageName == packageName }
}
