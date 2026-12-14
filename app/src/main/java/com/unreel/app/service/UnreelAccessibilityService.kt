// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.service

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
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
 * El corazón de Unreel.
 *
 * Android avisa a este servicio cada vez que cambia algo en la pantalla de Instagram o YouTube
 * (solo esas dos apps, ver res/xml/unreel_accessibility_service.xml). Miramos si la pantalla
 * actual es el visor de Reels/Shorts y, si lo es, pulsamos "atrás" por el usuario.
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

        // Los cambios de contenido llegan muchas veces por segundo: no revisamos en cada uno.
        if (!isNewScreen && now - lastCheckAt < CHECK_INTERVAL_MS) return
        lastCheckAt = now

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != packageName) return

        if (isNewScreen && UnreelPrefs.isDiagnosticMode(this)) {
            logViewIds(root)
        }

        // Tras pulsar "atrás" esperamos un poco para no encadenar varios "atrás" seguidos.
        if (now - lastBlockAt < BLOCK_COOLDOWN_MS) return

        for (rule in rules) {
            if (!UnreelPrefs.isRuleEnabled(this, rule.id)) continue
            if (matches(root, rule)) {
                lastBlockAt = now
                Log.i(TAG, "Regla '${rule.id}' activada: volviendo atrás")
                if (UnreelPrefs.isDiagnosticMode(this)) {
                    DiagnosticLog.add("🚫 Bloqueado: ${rule.appName} — ${rule.title}")
                }
                performGlobalAction(GLOBAL_ACTION_BACK)
                Toast.makeText(this, "Unreel: ${rule.title.lowercase()}", Toast.LENGTH_SHORT).show()
                return
            }
        }
    }

    /**
     * La regla se cumple si alguna de sus vistas está visible y ocupa la mayor parte de la
     * pantalla. Lo del tamaño evita falsos positivos: por ejemplo, una fila pequeña de Shorts
     * en la portada de YouTube no debe sacarte de la portada.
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
     * Modo diagnóstico: guarda los identificadores de la pantalla actual para verlos en Unreel
     * (y también los escribe en Logcat, filtro "tag:UnreelDiag", por si usas Android Studio).
     * Sirve para descubrir los identificadores nuevos cuando Instagram o YouTube cambian.
     */
    private fun logViewIds(root: AccessibilityNodeInfo) {
        val ids = linkedSetOf<String>()
        collectViewIds(root, ids, depth = 0)
        Log.d(DIAG_TAG, "=== ${root.packageName}: ${ids.size} identificadores ===")
        ids.forEach { Log.d(DIAG_TAG, it) }
        DiagnosticLog.add("Pantalla de ${root.packageName} (${ids.size} identificadores)", ids.toList())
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
        // Obligatorio implementarlo; Unreel no necesita hacer nada aquí.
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
