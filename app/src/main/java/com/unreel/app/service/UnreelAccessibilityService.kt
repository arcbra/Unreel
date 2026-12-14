// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.service

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.unreel.app.R
import com.unreel.app.data.DiagnosticLog
import com.unreel.app.data.UnreelPrefs
import com.unreel.app.rules.BlockRule
import com.unreel.app.rules.Rules

/**
 * The heart of Unreel.
 *
 * Android notifies this service every time something changes on the Instagram or YouTube screen
 * (only those two apps, see res/xml/unreel_accessibility_service.xml). We check whether the
 * current screen is the Reels/Shorts viewer and, if so, press "back" for the user.
 */
class UnreelAccessibilityService : AccessibilityService() {

    private var lastBlockAt = 0L
    private var lastCheckAt = 0L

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

        if (isNewScreen && UnreelPrefs.isDiagnosticMode(this)) {
            logViewIds(root)
        }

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
                val ruleTitle = getString(rule.titleRes)
                Toast.makeText(this, getString(R.string.blocked_toast, ruleTitle), Toast.LENGTH_SHORT).show()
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

    /**
     * Diagnostic mode: stores the view IDs of the current screen so they can be seen in Unreel
     * (and also writes them to Logcat, filter "tag:UnreelDiag", in case you use Android Studio).
     * Used to discover the new IDs when Instagram or YouTube change.
     * Only view IDs and class names are recorded, never on-screen text.
     */
    private fun logViewIds(root: AccessibilityNodeInfo) {
        val ids = linkedSetOf<String>()
        collectViewIds(root, ids, depth = 0)
        Log.d(DIAG_TAG, "=== ${root.packageName}: ${ids.size} view IDs ===")
        ids.forEach { Log.d(DIAG_TAG, it) }
        DiagnosticLog.add("Screen of ${root.packageName} (${ids.size} view IDs)", ids.toList())
    }

    private fun collectViewIds(node: AccessibilityNodeInfo, out: MutableSet<String>, depth: Int) {
        if (depth > MAX_DIAG_DEPTH || out.size >= MAX_DIAG_IDS) return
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
        const val MAX_DIAG_DEPTH = 40
        const val MAX_DIAG_IDS = 400
    }
}
