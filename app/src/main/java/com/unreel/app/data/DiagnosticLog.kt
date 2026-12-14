// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Registro del modo diagnóstico, solo en memoria (se pierde al cerrar la app).
 *
 * El servicio de accesibilidad escribe aquí y la pantalla de Unreel lo lee. Funciona porque los
 * dos viven en el mismo proceso. Un StateFlow es un "valor observable": cuando cambia, la
 * pantalla se redibuja sola.
 */
object DiagnosticLog {
    private const val MAX_ENTRIES = 8

    data class Entry(val time: String, val title: String, val lines: List<String>)

    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries.asStateFlow()

    fun add(title: String, lines: List<String> = emptyList()) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        // Lo más nuevo arriba; guardamos solo las últimas MAX_ENTRIES.
        _entries.value = (listOf(Entry(time, title, lines)) + _entries.value).take(MAX_ENTRIES)
    }

    fun clear() {
        _entries.value = emptyList()
    }

    /** Todo el registro como texto, para copiarlo y pegarlo (por ejemplo, en un issue). */
    fun asText(): String = _entries.value.joinToString("\n\n") { entry ->
        (listOf("[${entry.time}] ${entry.title}") + entry.lines).joinToString("\n")
    }
}
