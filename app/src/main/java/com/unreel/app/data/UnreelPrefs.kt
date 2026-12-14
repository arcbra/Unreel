// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.data

import android.content.Context
import android.content.SharedPreferences

/** Ajustes guardados en el propio móvil. Unreel no tiene servidor ni cuentas. */
object UnreelPrefs {
    private const val FILE = "unreel_prefs"
    private const val KEY_DIAGNOSTIC = "diagnostic_mode"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Todas las reglas vienen activadas por defecto. */
    fun isRuleEnabled(context: Context, ruleId: String): Boolean =
        prefs(context).getBoolean("rule_$ruleId", true)

    fun setRuleEnabled(context: Context, ruleId: String, enabled: Boolean) {
        prefs(context).edit().putBoolean("rule_$ruleId", enabled).apply()
    }

    fun isDiagnosticMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DIAGNOSTIC, false)

    fun setDiagnosticMode(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DIAGNOSTIC, enabled).apply()
    }
}
