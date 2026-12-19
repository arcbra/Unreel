// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Diagnostic mode log, kept in memory only (lost when the app process ends).
 *
 * The accessibility service writes here and the Unreel screen reads it. This works because both
 * live in the same process. A StateFlow is an "observable value": when it changes, the screen
 * redraws itself.
 *
 * The entries are technical (view IDs and blocks), so they are not translated.
 */
object DiagnosticLog {
    private const val MAX_ENTRIES = 25

    data class Entry(val time: String, val title: String, val lines: List<String>)

    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries.asStateFlow()

    fun add(title: String, lines: List<String> = emptyList()) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        // Newest first; keep only the last MAX_ENTRIES.
        _entries.value = (listOf(Entry(time, title, lines)) + _entries.value).take(MAX_ENTRIES)
    }

    fun clear() {
        _entries.value = emptyList()
    }

    /** The whole log as text, to copy and paste (for example, into a GitHub issue). */
    fun asText(): String = _entries.value.joinToString("\n\n") { entry ->
        (listOf("[${entry.time}] ${entry.title}") + entry.lines).joinToString("\n")
    }
}
