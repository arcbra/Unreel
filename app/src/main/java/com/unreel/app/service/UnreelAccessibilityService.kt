// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.unreel.app.data.DiagnosticLog
import com.unreel.app.data.UnreelPrefs
import com.unreel.app.rules.BlockRule
import com.unreel.app.rules.Rules

/**
 * The heart of Unreel.
 *
 * Android notifies this service every time something changes on the Instagram or YouTube screen
 * (only those two apps, see res/xml/unreel_accessibility_service.xml). We do two things:
 * 1. Cover the button that opens Reels/Shorts (see [ButtonCover]), so it can't be tapped.
 * 2. If the Reels/Shorts viewer opens anyway (from a link, the home page...), press "back".
 */
class UnreelAccessibilityService : AccessibilityService() {

    private var lastBlockAt = 0L
    private var lastCheckAt = 0L

    /** Diagnostic mode: the last list of view IDs we logged, so we don't log the same one twice. */
    private var lastLoggedIds: Set<String> = emptySet()

    /** One cover per rule, created the first time it's needed. Key: rule id. */
    private val covers = mutableMapOf<String, ButtonCover>()

    /**
     * We only hear from Instagram and YouTube. So when you leave them (home button, another app),
     * no event tells us to remove the covers. While a cover is showing, this timer checks every
     * half second which app is in front and removes the covers if it's not the right one.
     */
    private val handler = Handler(Looper.getMainLooper())
    private val coverWatcher = object : Runnable {
        override fun run() {
            // We only read the package name of the app in front, nothing from its screen.
            val root = rootInActiveWindow
            val rules = root?.packageName?.let { Rules.forPackage(it.toString()) }.orEmpty()
            if (root == null || rules.isEmpty()) {
                hideAllCovers()
            } else {
                updateCovers(root, rules)
            }
            if (covers.values.any { it.isShowing }) {
                handler.postDelayed(this, COVER_WATCH_INTERVAL_MS)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return
        val rules = Rules.forPackage(packageName)
        if (rules.isEmpty()) return

        val now = SystemClock.elapsedRealtime()
        val isNewScreen = event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED

        // Content-change events arrive many times per second: we don't check every one.
        if (!isNewScreen && now - lastCheckAt < CHECK_INTERVAL_MS) return
        lastCheckAt = now

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != packageName) return

        if (UnreelPrefs.isDiagnosticMode(this)) {
            logViewIds(root)
        }

        updateCovers(root, rules)

        // After pressing "back", wait a little so we don't fire several "back" presses in a row.
        if (now - lastBlockAt < BLOCK_COOLDOWN_MS) return

        for (rule in rules) {
            if (!UnreelPrefs.isRuleEnabled(this, rule.id)) continue
            if (matches(root, rule)) {
                lastBlockAt = now
                Log.i(TAG, "Rule '${rule.id}' matched: going back")
                if (UnreelPrefs.isDiagnosticMode(this)) {
                    DiagnosticLog.add("🚫 Blocked: ${rule.id}")
                }
                performGlobalAction(GLOBAL_ACTION_BACK)
                Toast.makeText(this, getString(rule.blockedMessageRes), Toast.LENGTH_SHORT).show()
                return
            }
        }
    }

    /**
     * The rule matches if any of its views is visible and covers most of the screen. The size
     * check avoids false positives: for example, a small row of Shorts on the YouTube home page
     * must not kick you out of the home page.
     */
    private fun matches(root: AccessibilityNodeInfo, rule: BlockRule): Boolean {
        val screenHeight = resources.displayMetrics.heightPixels
        val bounds = Rect()
        for (viewId in rule.viewIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(viewId)
            for (node in nodes) {
                if (!node.isVisibleToUser) continue
                node.getBoundsInScreen(bounds)
                if (bounds.height() >= screenHeight * MIN_SCREEN_FRACTION) return true
            }
        }
        return false
    }

    /** Puts each rule's cover over its button, or removes it if the button isn't on screen. */
    private fun updateCovers(root: AccessibilityNodeInfo, rules: List<BlockRule>) {
        for (rule in rules) {
            if (rule.entryButtonIds.isEmpty() && rule.entryButtonLabels.isEmpty()) continue
            val bounds = if (UnreelPrefs.isRuleEnabled(this, rule.id)) findEntryButton(root, rule) else null
            if (bounds == null) {
                covers[rule.id]?.hide()
                continue
            }
            val cover = covers.getOrPut(rule.id) { ButtonCover(this, getString(rule.blockedMessageRes)) }
            val wasShowing = cover.isShowing
            cover.showAt(bounds)
            if (!wasShowing) {
                if (UnreelPrefs.isDiagnosticMode(this)) DiagnosticLog.add("🙈 Covered button: ${rule.id}")
                handler.removeCallbacks(coverWatcher)
                handler.postDelayed(coverWatcher, COVER_WATCH_INTERVAL_MS)
            }
        }
    }

    /**
     * Looks for the button that opens the blocked screen and returns where it is on screen, or
     * null if it's not there. Only buttons in the bottom part of the screen count: that's where
     * the tab bar is, and it avoids covering, say, a "Shorts" heading on the YouTube home page.
     */
    private fun findEntryButton(root: AccessibilityNodeInfo, rule: BlockRule): Rect? {
        val screenHeight = resources.displayMetrics.heightPixels
        val candidates = mutableListOf<AccessibilityNodeInfo>()
        rule.entryButtonIds.forEach { candidates += root.findAccessibilityNodeInfosByViewId(it) }
        for (label in rule.entryButtonLabels) {
            // findAccessibilityNodeInfosByText also returns partial matches ("Shorts for you"),
            // so we keep only the nodes whose text or description is exactly the label.
            candidates += root.findAccessibilityNodeInfosByText(label).filter { node ->
                node.text?.toString().equals(label, ignoreCase = true) ||
                    node.contentDescription?.toString().equals(label, ignoreCase = true)
            }
        }

        val bounds = Rect()
        for (node in candidates) {
            if (!node.isVisibleToUser) continue
            // The label is often a small text inside the real button: go up to the tappable parent.
            val button = clickableAncestor(node)
            button.getBoundsInScreen(bounds)
            if (bounds.isEmpty) continue
            if (bounds.top >= screenHeight * BOTTOM_BAR_START_FRACTION) return Rect(bounds)
        }
        return null
    }

    private fun clickableAncestor(node: AccessibilityNodeInfo): AccessibilityNodeInfo {
        var current = node
        repeat(MAX_CLICKABLE_LEVELS) {
            if (current.isClickable) return current
            current = current.parent ?: return node
        }
        return if (current.isClickable) current else node
    }

    private fun hideAllCovers() {
        covers.values.forEach { it.hide() }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        // The service is being turned off: remove our rectangles from the screen.
        handler.removeCallbacks(coverWatcher)
        hideAllCovers()
        return super.onUnbind(intent)
    }

    /**
     * Diagnostic mode: stores the view IDs of the current screen so they can be seen in Unreel
     * (and also writes them to Logcat, filter "tag:UnreelDiag", in case you use Android Studio).
     * Used to discover the new IDs when Instagram or YouTube change.
     *
     * Only views that are visible right now are listed, and a new entry is added only when that
     * list changes. YouTube and Instagram change tabs and screens without opening a new window, so
     * this catches those changes too (search, chats, the Shorts row on the home page...).
     * Only view IDs and class names are recorded, never on-screen text.
     */
    private fun logViewIds(root: AccessibilityNodeInfo) {
        val ids = linkedSetOf<String>()
        collectViewIds(root, ids, depth = 0)
        if (ids == lastLoggedIds) return
        lastLoggedIds = ids
        Log.d(DIAG_TAG, "=== ${root.packageName}: ${ids.size} view IDs ===")
        ids.forEach { Log.d(DIAG_TAG, it) }
        DiagnosticLog.add("Screen of ${root.packageName} (${ids.size} view IDs)", ids.toList())
    }

    private fun collectViewIds(node: AccessibilityNodeInfo, out: MutableSet<String>, depth: Int) {
        if (depth > MAX_DIAG_DEPTH || out.size >= MAX_DIAG_IDS) return
        if (!node.isVisibleToUser) return // Hidden views (and everything inside them) are skipped.
        node.viewIdResourceName?.let { out.add("$it  (${node.className})") }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectViewIds(child, out, depth + 1)
        }
    }

    override fun onInterrupt() {
        // Required by Android; Unreel has nothing to do here.
    }

    private companion object {
        const val TAG = "Unreel"
        const val DIAG_TAG = "UnreelDiag"
        const val CHECK_INTERVAL_MS = 300L
        const val BLOCK_COOLDOWN_MS = 1500L
        const val MIN_SCREEN_FRACTION = 0.6f
        const val BOTTOM_BAR_START_FRACTION = 0.75f
        const val MAX_CLICKABLE_LEVELS = 3
        const val COVER_WATCH_INTERVAL_MS = 500L
        const val MAX_DIAG_DEPTH = 40
        const val MAX_DIAG_IDS = 400
    }
}
