// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.rules

import androidx.annotation.StringRes
import com.unreel.app.R

/**
 * A blocking rule: "if any of these views shows up in [packageName] covering most of the screen,
 * get out of there".
 *
 * [viewIds] are the internal identifiers Instagram and YouTube give to their screens. They can
 * change when those apps update: if a rule stops working, turn on diagnostic mode in Unreel and
 * look for the new IDs.
 *
 * [entryButtonIds] and [entryButtonLabels] find the button that opens that screen (for example, the
 * "Shorts" tab in YouTube's bottom bar). Unreel covers it so it can't be seen or tapped. Labels are
 * compared with the button's text or accessibility description; we never store them.
 *
 * [titleRes], [descriptionRes] and [blockedMessageRes] point to texts in res/values/strings.xml so
 * they can be translated.
 */
data class BlockRule(
    val id: String,
    val appName: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val blockedMessageRes: Int,
    val packageName: String,
    val viewIds: List<String>,
    val entryButtonIds: List<String> = emptyList(),
    val entryButtonLabels: List<String> = emptyList(),
)

object Rules {
    const val INSTAGRAM = "com.instagram.android"
    const val YOUTUBE = "com.google.android.youtube"

    val all: List<BlockRule> = listOf(
        BlockRule(
            id = "instagram_reels",
            appName = "Instagram",
            titleRes = R.string.rule_instagram_reels_title,
            descriptionRes = R.string.rule_instagram_reels_description,
            blockedMessageRes = R.string.rule_instagram_reels_blocked,
            packageName = INSTAGRAM,
            // TODO: verify with diagnostic mode on the current Instagram version.
            viewIds = listOf(
                "$INSTAGRAM:id/clips_viewer_view_pager",
                "$INSTAGRAM:id/clips_viewer_container",
            ),
            // TODO: verify with diagnostic mode (Reels tab in the bottom bar).
            entryButtonIds = listOf("$INSTAGRAM:id/clips_tab"),
            entryButtonLabels = listOf("Reels"),
        ),
        BlockRule(
            id = "youtube_shorts",
            appName = "YouTube",
            titleRes = R.string.rule_youtube_shorts_title,
            descriptionRes = R.string.rule_youtube_shorts_description,
            blockedMessageRes = R.string.rule_youtube_shorts_blocked,
            packageName = YOUTUBE,
            // Verified on 18/12/2026: blocking works on the current YouTube version.
            viewIds = listOf(
                "$YOUTUBE:id/reel_recycler",
                "$YOUTUBE:id/reel_player_page_container",
                "$YOUTUBE:id/reel_watch_player",
            ),
            // The tabs of the bottom bar (inside "pivot_bar") have no view ID of their own, so we
            // find the Shorts tab by its label. It's "Shorts" in every language.
            entryButtonLabels = listOf("Shorts"),
        ),
    )

    fun forPackage(packageName: String): List<BlockRule> =
        all.filter { it.packageName == packageName }
}
